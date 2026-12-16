package dao;

import model.StockTransaction;
import model.TransactionDetail;
import model.TransactionFilter;
import util.AppException;
import util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class StockTransactionDao {
    private static final String SELECT =
            "SELECT t.transaction_id, t.transaction_code, t.transaction_type, t.transaction_date, "
                    + "t.warehouse_id, w.warehouse_name, t.supplier_id, s.supplier_name, t.recipient_name, "
                    + "t.status, t.note, t.created_by, u.full_name, t.created_at, t.confirmed_at "
                    + "FROM stock_transactions t "
                    + "JOIN warehouses w ON w.warehouse_id = t.warehouse_id "
                    + "LEFT JOIN suppliers s ON s.supplier_id = t.supplier_id "
                    + "JOIN users u ON u.user_id = t.created_by ";

    private static StockTransaction mapHeader(ResultSet rs) throws SQLException {
        return new StockTransaction(rs.getInt(1), rs.getString(2), rs.getString(3), toLdt(rs.getTimestamp(4)),
                rs.getInt(5), rs.getString(6), (Integer) rs.getObject(7), rs.getString(8), rs.getString(9),
                rs.getString(10), rs.getString(11), rs.getInt(12), rs.getString(13),
                toLdt(rs.getTimestamp(14)), toLdt(rs.getTimestamp(15)), new ArrayList<>());
    }

    private static LocalDateTime toLdt(Timestamp t) {
        return t == null ? null : t.toLocalDateTime();
    }

    /** Sinh ma phieu dang PN/PX/DC + yyyyMMdd + "-" + so thu tu 4 chu so trong ngay. */
    public String nextCode(Connection c, String prefix) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT MAX(transaction_code) FROM stock_transactions WHERE transaction_code LIKE ?")) {
            ps.setString(1, prefix + "-%");
            try (ResultSet rs = ps.executeQuery()) {
                int next = 1;
                if (rs.next() && rs.getString(1) != null) {
                    String max = rs.getString(1);
                    next = Integer.parseInt(max.substring(max.lastIndexOf('-') + 1)) + 1;
                }
                return String.format("%s-%04d", prefix, next);
            }
        }
    }

    public int insertHeader(Connection c, StockTransaction t) throws SQLException {
        String sql = "INSERT INTO stock_transactions (transaction_code, transaction_type, transaction_date, "
                + "warehouse_id, supplier_id, recipient_name, status, note, created_by) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.code());
            ps.setString(2, t.type());
            ps.setTimestamp(3, Timestamp.valueOf(t.date()));
            ps.setInt(4, t.warehouseId());
            ps.setObject(5, t.supplierId());
            ps.setString(6, t.recipientName());
            ps.setString(7, t.status());
            ps.setString(8, t.note());
            ps.setInt(9, t.createdBy());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public void updateHeader(Connection c, StockTransaction t) throws SQLException {
        String sql = "UPDATE stock_transactions SET transaction_date=?, warehouse_id=?, supplier_id=?, "
                + "recipient_name=?, note=? WHERE transaction_id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(t.date()));
            ps.setInt(2, t.warehouseId());
            ps.setObject(3, t.supplierId());
            ps.setString(4, t.recipientName());
            ps.setString(5, t.note());
            ps.setInt(6, t.id());
            ps.executeUpdate();
        }
    }

    public void replaceDetails(Connection c, int txId, List<TransactionDetail> details) throws SQLException {
        try (PreparedStatement del = c.prepareStatement("DELETE FROM stock_transaction_details WHERE transaction_id=?")) {
            del.setInt(1, txId);
            del.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO stock_transaction_details (transaction_id, product_id, quantity, unit_price, line_note) "
                        + "VALUES (?,?,?,?,?)")) {
            for (TransactionDetail d : details) {
                ps.setInt(1, txId);
                ps.setInt(2, d.productId());
                ps.setInt(3, d.quantity());
                ps.setBigDecimal(4, d.unitPrice());
                ps.setString(5, d.lineNote());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** Khoa dong phieu (SELECT ... FOR UPDATE) va nap kem chi tiet. Tra ve null neu khong co. */
    public StockTransaction lockById(Connection c, int id) throws SQLException {
        return loadById(c, id, true);
    }

    public StockTransaction findById(int id) {
        try (Connection c = DbConnection.getConnection()) {
            return loadById(c, id, false);
        } catch (SQLException e) {
            throw DbConnection.translate(e);
        }
    }

    private StockTransaction loadById(Connection c, int id, boolean lock) throws SQLException {
        String sql = SELECT + "WHERE t.transaction_id = ?" + (lock ? " FOR UPDATE" : "");
        StockTransaction header;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                header = mapHeader(rs);
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT d.detail_id, d.product_id, p.sku, p.product_name, p.unit, d.quantity, d.unit_price, d.line_note "
                        + "FROM stock_transaction_details d JOIN products p ON p.product_id = d.product_id "
                        + "WHERE d.transaction_id = ? ORDER BY d.detail_id")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    header.details().add(new TransactionDetail(rs.getInt(1), rs.getInt(2), rs.getString(3),
                            rs.getString(4), rs.getString(5), rs.getInt(6), rs.getBigDecimal(7), rs.getString(8)));
                }
            }
        }
        return header;
    }

    public void markConfirmed(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE stock_transactions SET status='CONFIRMED', confirmed_at=NOW() WHERE transaction_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void markCancelled(Connection c, int id, String newNote) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE stock_transactions SET status='CANCELLED', cancelled_at=NOW(), note=? WHERE transaction_id=?")) {
            ps.setString(1, newNote);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void delete(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM stock_transactions WHERE transaction_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<StockTransaction> search(TransactionFilter f) {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (f.type() != null && !f.type().isEmpty()) {
            sql.append(" AND t.transaction_type = ?");
            params.add(f.type());
        }
        if (f.code() != null && !f.code().isBlank()) {
            sql.append(" AND t.transaction_code LIKE ?");
            params.add("%" + f.code().trim() + "%");
        }
        if (f.from() != null) {
            sql.append(" AND t.transaction_date >= ?");
            params.add(Timestamp.valueOf(f.from().atStartOfDay()));
        }
        if (f.to() != null) {
            sql.append(" AND t.transaction_date < ?");
            params.add(Timestamp.valueOf(f.to().plusDays(1).atStartOfDay()));
        }
        if (f.warehouseId() != null) {
            sql.append(" AND t.warehouse_id = ?");
            params.add(f.warehouseId());
        }
        if (f.supplierId() != null) {
            sql.append(" AND t.supplier_id = ?");
            params.add(f.supplierId());
        }
        if (f.creator() != null && !f.creator().isBlank()) {
            sql.append(" AND (u.full_name LIKE ? OR u.username LIKE ?)");
            params.add("%" + f.creator().trim() + "%");
            params.add("%" + f.creator().trim() + "%");
        }
        if (f.status() != null && !f.status().isEmpty()) {
            sql.append(" AND t.status = ?");
            params.add(f.status());
        }
        sql.append(" ORDER BY t.transaction_date DESC, t.transaction_id DESC");
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<StockTransaction> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapHeader(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw DbConnection.translate(e);
        }
    }

    /** Dung cho kiem tra ton tai khi can. */
    public static void requireFound(Object o) {
        if (o == null) {
            throw new AppException("Không tìm thấy phiếu (có thể đã bị xóa).");
        }
    }
}
