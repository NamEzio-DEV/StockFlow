package service;

import dao.ProductDao;
import dao.StockBalanceDao;
import dao.StockTransactionDao;
import dao.SupplierDao;
import dao.WarehouseDao;
import model.Product;
import model.StockTransaction;
import model.Supplier;
import model.TransactionDetail;
import model.TransactionFilter;
import model.User;
import model.Warehouse;
import util.AppException;
import util.DbConnection;
import util.Validator;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Quy tac nghiep vu phieu nhap/xuat/dieu chinh: luu nhap, xac nhan, huy, xoa nhap. */
public class TransactionService {
    private final StockTransactionDao txDao = new StockTransactionDao();
    private final StockBalanceDao balanceDao = new StockBalanceDao();
    private final ProductDao productDao = new ProductDao();
    private final WarehouseDao warehouseDao = new WarehouseDao();
    private final SupplierDao supplierDao = new SupplierDao();

    @FunctionalInterface
    private interface Work<T> {
        T run(Connection c) throws SQLException;
    }

    private <T> T inTransaction(Work<T> work) {
        try (Connection c = DbConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                T result = work.run(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                try {
                    c.rollback();
                } catch (SQLException ignored) {
                    // giu nguyen loi goc
                }
                if (e instanceof SQLException se) {
                    throw DbConnection.translate(se);
                }
                throw (RuntimeException) e;
            }
        } catch (SQLException e) {
            throw DbConnection.translate(e);
        }
    }

    public List<StockTransaction> search(TransactionFilter filter) {
        return txDao.search(filter);
    }

    public StockTransaction get(int id) {
        StockTransaction t = txDao.findById(id);
        StockTransactionDao.requireFound(t);
        return t;
    }

    /** Luu phieu o trang thai Nhap (tao moi neu id null). Khong thay doi ton. @return id phieu. */
    public int saveDraft(StockTransaction in, User actor) {
        validate(in);
        return inTransaction(c -> {
            if (in.id() == null) {
                String prefix = switch (in.type()) {
                    case StockTransaction.IN -> "PN";
                    case StockTransaction.OUT -> "PX";
                    default -> "DC";
                } + in.date().toLocalDate().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
                StockTransaction toSave = new StockTransaction(null, txDao.nextCode(c, prefix), in.type(), in.date(),
                        in.warehouseId(), null, in.supplierId(), null, in.recipientName(), StockTransaction.DRAFT,
                        in.note(), actor.userId(), null, null, null, in.details());
                int id = txDao.insertHeader(c, toSave);
                txDao.replaceDetails(c, id, in.details());
                return id;
            }
            StockTransaction current = txDao.lockById(c, in.id());
            StockTransactionDao.requireFound(current);
            if (!StockTransaction.DRAFT.equals(current.status())) {
                throw new AppException("Chỉ sửa được phiếu ở trạng thái Nháp.");
            }
            txDao.updateHeader(c, in);
            txDao.replaceDetails(c, in.id(), in.details());
            return in.id();
        });
    }

    /** Xac nhan phieu nhap: cap nhat ton va trang thai trong cung mot transaction CSDL. */
    public void confirm(int id) {
        inTransaction(c -> {
            StockTransaction t = txDao.lockById(c, id);
            StockTransactionDao.requireFound(t);
            if (!StockTransaction.DRAFT.equals(t.status())) {
                throw new AppException("Chỉ xác nhận được phiếu ở trạng thái Nháp.");
            }
            if (t.details().isEmpty()) {
                throw new AppException("Phiếu chưa có dòng hàng nào.");
            }
            applyStock(c, t, 1, "Không đủ tồn kho");
            txDao.markConfirmed(c, id);
            return null;
        });
    }

    /**
     * Huy phieu. Phieu Nhap: chi doi trang thai. Phieu Da xac nhan: hoan tac ton (chi ADMIN),
     * tu choi neu viec hoan tac lam ton am. Giu lai phieu de truy vet.
     */
    public void cancel(int id, String reason, User actor) {
        String r = Validator.required(reason, "Lý do hủy", 200);
        inTransaction(c -> {
            StockTransaction t = txDao.lockById(c, id);
            StockTransactionDao.requireFound(t);
            if (StockTransaction.CANCELLED.equals(t.status())) {
                throw new AppException("Phiếu đã được hủy trước đó.");
            }
            if (StockTransaction.CONFIRMED.equals(t.status())) {
                if (!"ADMIN".equals(actor.roleName())) {
                    throw new AppException("Chỉ quản trị viên mới được hủy phiếu đã xác nhận.");
                }
                applyStock(c, t, -1, "Không thể hủy vì sẽ làm tồn kho âm");
            }
            String old = t.note() == null ? "" : t.note() + " ";
            String note = old + "[Hủy bởi " + actor.username() + ": " + r + "]";
            if (note.length() > 500) {
                note = note.substring(note.length() - 500);
            }
            txDao.markCancelled(c, id, note);
            return null;
        });
    }

    public void deleteDraft(int id) {
        inTransaction(c -> {
            StockTransaction t = txDao.lockById(c, id);
            StockTransactionDao.requireFound(t);
            if (!StockTransaction.DRAFT.equals(t.status())) {
                throw new AppException("Chỉ xóa được phiếu Nháp. Phiếu đã xác nhận phải hủy hoặc lập phiếu điều chỉnh.");
            }
            txDao.delete(c, id);
            return null;
        });
    }

    /** sign = +1: ap dung phieu; -1: hoan tac. Khoa dong ton theo thu tu product_id de tranh deadlock. */
    private void applyStock(Connection c, StockTransaction t, int sign, String errorPrefix) throws SQLException {
        List<TransactionDetail> sorted = new ArrayList<>(t.details());
        sorted.sort(Comparator.comparingInt(TransactionDetail::productId));
        for (TransactionDetail d : sorted) {
            int current = balanceDao.quantityForUpdate(c, t.warehouseId(), d.productId());
            int change = sign * StockTransaction.delta(t.type(), d.quantity());
            int updated = current + change;
            if (updated < 0) {
                throw new AppException(errorPrefix + " - " + d.sku() + " " + d.productName() + " (kho "
                        + t.warehouseName() + "): tồn hiện có " + current + ", cần thay đổi " + change + ".");
            }
            balanceDao.setQuantity(c, t.warehouseId(), d.productId(), updated);
        }
    }

    private void validate(StockTransaction t) {
        if (t.date() == null) {
            throw new AppException("Vui lòng nhập ngày lập phiếu.");
        }
        if (t.date().isAfter(LocalDateTime.now().plusDays(1))) {
            throw new AppException("Ngày lập phiếu không được ở tương lai.");
        }
        Set<Integer> warehouses = warehouseDao.search("", true).stream().map(Warehouse::id).collect(Collectors.toSet());
        if (!warehouses.contains(t.warehouseId())) {
            throw new AppException("Vui lòng chọn kho đang hoạt động.");
        }
        switch (t.type()) {
            case StockTransaction.IN -> {
                Set<Integer> suppliers = supplierDao.search("", true).stream().map(Supplier::id)
                        .collect(Collectors.toSet());
                if (t.supplierId() == null || !suppliers.contains(t.supplierId())) {
                    throw new AppException("Vui lòng chọn nhà cung cấp đang hoạt động.");
                }
            }
            case StockTransaction.OUT -> Validator.required(t.recipientName(), "Người nhận/khách hàng", 150);
            case StockTransaction.ADJUST -> Validator.required(t.note(), "Lý do điều chỉnh", 500);
            default -> throw new AppException("Loại phiếu không hợp lệ.");
        }
        if (t.note() != null && t.note().length() > 500) {
            throw new AppException("Ghi chú tối đa 500 ký tự.");
        }
        if (t.details() == null || t.details().isEmpty()) {
            throw new AppException("Phiếu phải có ít nhất một dòng hàng.");
        }
        Set<Integer> activeProducts = productDao.search("", null, true).stream().map(Product::id)
                .collect(Collectors.toSet());
        Set<Integer> seen = new HashSet<>();
        for (TransactionDetail d : t.details()) {
            String label = d.sku() == null ? "Mặt hàng" : d.sku();
            if (!activeProducts.contains(d.productId())) {
                throw new AppException(label + ": mặt hàng không tồn tại hoặc đã ngừng hoạt động.");
            }
            if (!seen.add(d.productId())) {
                throw new AppException(label + ": mặt hàng bị lặp, hãy gộp thành một dòng.");
            }
            if (StockTransaction.ADJUST.equals(t.type())) {
                if (d.quantity() == 0) {
                    throw new AppException(label + ": số lượng điều chỉnh phải khác 0.");
                }
            } else if (d.quantity() <= 0) {
                throw new AppException(label + ": số lượng phải lớn hơn 0.");
            }
            if (d.unitPrice() == null || d.unitPrice().signum() < 0) {
                throw new AppException(label + ": đơn giá không hợp lệ.");
            }
            if (d.unitPrice().compareTo(new BigDecimal("9999999999999.99")) > 0) {
                throw new AppException(label + ": đơn giá quá lớn.");
            }
            if (d.lineNote() != null && d.lineNote().length() > 255) {
                throw new AppException(label + ": ghi chú dòng tối đa 255 ký tự.");
            }
        }
    }
}
