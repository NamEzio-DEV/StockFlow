package view;

import controller.InventoryController;
import controller.ProductController;
import controller.SupplierController;
import controller.TransactionController;
import controller.WarehouseController;
import model.Product;
import model.StockTransaction;
import model.Supplier;
import model.TransactionDetail;
import model.Warehouse;
import util.AppException;
import util.Session;
import util.Validator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Lap/xem/sua phieu nhap, xuat, dieu chinh. */
public class TransactionDialog extends JDialog {
    private final TransactionController controller = new TransactionController();
    private final InventoryController inventory = new InventoryController();

    private final String type;
    private Integer txId;
    private String status = StockTransaction.DRAFT;
    private boolean changed;

    private final JTextField txtCode = new JTextField(16);
    private final JTextField txtDate = new JTextField(Validator.DATE_TIME.format(LocalDateTime.now()), 14);
    private final JComboBox<Item> cboWarehouse = new JComboBox<>();
    private final JComboBox<Item> cboSupplier = new JComboBox<>();
    private final JTextField txtRecipient = new JTextField(22);
    private final JTextField txtNote = new JTextField(30);
    private final JLabel lblStatus = new JLabel();

    private final JComboBox<Item> cboProduct = new JComboBox<>();
    private final JTextField txtProductSearch = new JTextField(14);
    private final JTextField txtQty = new JTextField(6);
    private final JTextField txtPrice = new JTextField(10);
    private final JTextField txtLineNote = new JTextField(14);
    private final JLabel lblAvailable = new JLabel(" ");
    private final JLabel lblTotal = new JLabel("Tổng tiền: 0");
    private final Map<Integer, Product> products = new HashMap<>();
    private final List<Item> allProductItems = new ArrayList<>();
    private boolean updatingProductChoices;

    private final List<TransactionDetail> lines = new ArrayList<>();
    private final DefaultTableModel linesModel =
            Ui.tableModel("Mã hàng", "Tên hàng", "ĐVT", "Số lượng", "Đơn giá", "Thành tiền", "Ghi chú");
    private final JTable linesTable = new JTable(linesModel);

    private final JButton btnAddLine = new JButton("Thêm dòng");
    private final JButton btnRemoveLine = new JButton("Xóa dòng");
    private final JButton btnSave = new JButton("Lưu nháp");
    private final JButton btnConfirm = new JButton("Xác nhận phiếu");
    private final JButton btnCancel = new JButton("Hủy phiếu");
    private final JButton btnExport = new JButton("Xuất PDF");

    public TransactionDialog(Window owner, String type, Integer txId) {
        super(owner, StockTransaction.typeLabel(type), ModalityType.APPLICATION_MODAL);
        this.type = type;
        this.txId = txId;
        buildUi();
        loadLookups();
        if (txId != null) {
            Ui.run(this, () -> showTransaction(controller.get(txId)));
        } else {
            refreshStatus();
        }
        updateAvailable();
        setSize(940, 640);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    public boolean isChanged() {
        return changed;
    }

    private void buildUi() {
        setLayout(new BorderLayout(8, 8));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        txtCode.setEditable(false);
        txtCode.setText("(tự sinh khi lưu)");
        List<String> labels = new ArrayList<>(List.of("Mã phiếu", "Ngày lập (*)", "Kho (*)"));
        List<JComponent> fields = new ArrayList<>(List.of(txtCode, txtDate, cboWarehouse));
        if (StockTransaction.IN.equals(type)) {
            labels.add("Nhà cung cấp (*)");
            fields.add(cboSupplier);
        } else if (StockTransaction.OUT.equals(type)) {
            labels.add("Người nhận/Khách hàng (*)");
            fields.add(txtRecipient);
        }
        labels.add(StockTransaction.ADJUST.equals(type) ? "Lý do điều chỉnh (*)" : "Ghi chú");
        fields.add(txtNote);
        labels.add("Trạng thái");
        fields.add(lblStatus);
        add(Ui.form("Thông tin " + StockTransaction.typeLabel(type).toLowerCase(),
                labels.toArray(new String[0]), fields.toArray(new JComponent[0])), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(6, 6));
        JPanel addBar = new JPanel(new BorderLayout(4, 2));
        addBar.setBorder(BorderFactory.createTitledBorder("Dòng hàng"));
        JPanel entryBar = new JPanel(new java.awt.GridLayout(2, 1, 0, 2));
        JPanel productBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JPanel detailsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        cboProduct.setPrototypeDisplayValue(new Item(0, "SP000 - Tên mặt hàng dài dài dài dài"));
        productBar.add(new JLabel("Tìm mã/tên:"));
        productBar.add(txtProductSearch);
        productBar.add(new JLabel("Hàng hóa:"));
        productBar.add(cboProduct);
        productBar.add(new JLabel(StockTransaction.ADJUST.equals(type) ? "SL (+/-):" : "SL:"));
        productBar.add(txtQty);
        productBar.add(new JLabel("Đơn giá:"));
        productBar.add(txtPrice);
        detailsBar.add(new JLabel("Ghi chú:"));
        detailsBar.add(txtLineNote);
        detailsBar.add(btnAddLine);
        detailsBar.add(btnRemoveLine);
        entryBar.add(productBar);
        entryBar.add(detailsBar);
        addBar.add(entryBar, BorderLayout.CENTER);
        if (!StockTransaction.IN.equals(type)) {
            JPanel availabilityBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            availabilityBar.add(lblAvailable);
            addBar.add(availabilityBar, BorderLayout.SOUTH);
        }
        center.add(addBar, BorderLayout.NORTH);

        linesTable.setRowHeight(24);
        linesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Ui.rightAlign(linesTable, 3, 4, 5);
        center.add(new JScrollPane(linesTable), BorderLayout.CENTER);
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.add(lblTotal);
        center.add(totalPanel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        JButton btnClose = new JButton("Đóng");
        buttons.add(btnSave);
        buttons.add(btnConfirm);
        buttons.add(btnCancel);
        buttons.add(btnExport);
        buttons.add(btnClose);
        add(buttons, BorderLayout.SOUTH);

        cboProduct.addActionListener(e -> {
            if (updatingProductChoices) return;
            Product p = products.get(Item.selectedId(cboProduct));
            if (p != null && !StockTransaction.ADJUST.equals(type)) {
                txtPrice.setText(p.defaultPrice().toPlainString());
            } else if (StockTransaction.ADJUST.equals(type) && txtPrice.getText().isBlank()) {
                txtPrice.setText("0");
            }
            updateAvailable();
        });
        txtProductSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterProducts(); }
            @Override public void removeUpdate(DocumentEvent e) { filterProducts(); }
            @Override public void changedUpdate(DocumentEvent e) { filterProducts(); }
        });
        cboWarehouse.addActionListener(e -> updateAvailable());
        btnAddLine.addActionListener(e -> Ui.run(this, this::addLine));
        btnRemoveLine.addActionListener(e -> removeLine());
        btnSave.addActionListener(e -> Ui.run(this, this::saveDraft));
        btnConfirm.addActionListener(e -> Ui.run(this, this::confirmTransaction));
        btnCancel.addActionListener(e -> Ui.run(this, this::cancelTransaction));
        btnExport.addActionListener(e -> {
            if (txId == null) {
                Ui.error(this, "Hãy lưu phiếu trước khi xuất PDF.");
                return;
            }
            Ui.run(this, () -> Ui.exportTransactionPdf(this, controller.get(txId)));
        });
        btnClose.addActionListener(e -> dispose());
    }

    private void loadLookups() {
        List<Warehouse> whs = Ui.load(this, () -> new WarehouseController().search("", true));
        whs.forEach(w -> cboWarehouse.addItem(new Item(w.id(), w.code() + " - " + w.name())));
        List<Supplier> sups = Ui.load(this, () -> new SupplierController().search("", true));
        sups.forEach(s -> cboSupplier.addItem(new Item(s.id(), s.code() + " - " + s.name())));
        List<Product> prods = Ui.load(this, () -> new ProductController().search("", null, true));
        for (Product p : prods) {
            products.put(p.id(), p);
            allProductItems.add(new Item(p.id(), p.sku() + " - " + p.name()));
        }
        filterProducts();
        txtQty.setText("");
        if (!prods.isEmpty() && !StockTransaction.ADJUST.equals(type)) {
            txtPrice.setText(prods.get(0).defaultPrice().toPlainString());
        } else {
            txtPrice.setText("0");
        }
    }

    private void filterProducts() {
        if (allProductItems.isEmpty()) return;
        Integer selectedId = Item.selectedId(cboProduct);
        String query = txtProductSearch.getText().trim().toLowerCase(java.util.Locale.ROOT);
        updatingProductChoices = true;
        try {
            cboProduct.removeAllItems();
            for (Item item : allProductItems) {
                if (query.isEmpty() || item.label().toLowerCase(java.util.Locale.ROOT).contains(query)) {
                    cboProduct.addItem(item);
                }
            }
            Item.select(cboProduct, selectedId);
            if (cboProduct.getSelectedIndex() < 0 && cboProduct.getItemCount() > 0) {
                cboProduct.setSelectedIndex(0);
            }
        } finally {
            updatingProductChoices = false;
        }
        Product selected = products.get(Item.selectedId(cboProduct));
        if (selected != null && !StockTransaction.ADJUST.equals(type)) {
            txtPrice.setText(selected.defaultPrice().toPlainString());
        }
        updateAvailable();
    }

    private void updateAvailable() {
        Integer wid = Item.selectedId(cboWarehouse);
        Integer pid = Item.selectedId(cboProduct);
        if (StockTransaction.IN.equals(type) || wid == null || pid == null) {
            lblAvailable.setText(" ");
            return;
        }
        try {
            lblAvailable.setText("Tồn khả dụng: " + inventory.available(wid, pid));
        } catch (RuntimeException e) {
            lblAvailable.setText("Tồn khả dụng: ?");
        }
    }

    private void showTransaction(StockTransaction t) {
        txId = t.id();
        status = t.status();
        txtCode.setText(t.code());
        txtDate.setText(Ui.dateTime(t.date()));
        ensureItem(cboWarehouse, t.warehouseId(), t.warehouseName());
        Item.select(cboWarehouse, t.warehouseId());
        if (t.supplierId() != null) {
            ensureItem(cboSupplier, t.supplierId(), t.supplierName());
            Item.select(cboSupplier, t.supplierId());
        }
        txtRecipient.setText(t.recipientName() == null ? "" : t.recipientName());
        txtNote.setText(t.note() == null ? "" : t.note());
        lines.clear();
        lines.addAll(t.details());
        renderLines();
        refreshStatus();
    }

    private static void ensureItem(JComboBox<Item> combo, Integer id, String label) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (java.util.Objects.equals(combo.getItemAt(i).id(), id)) {
                return;
            }
        }
        combo.addItem(new Item(id, label));
    }

    private void refreshStatus() {
        lblStatus.setText(StockTransaction.statusLabel(status));
        boolean draft = StockTransaction.DRAFT.equals(status);
        for (JComponent c : new JComponent[]{txtDate, cboWarehouse, cboSupplier, txtRecipient, txtNote,
                cboProduct, txtQty, txtPrice, txtLineNote, btnAddLine, btnRemoveLine, btnSave, btnConfirm}) {
            c.setEnabled(draft);
        }
        txtCode.setEnabled(true);
        boolean cancellable = txId != null && !StockTransaction.CANCELLED.equals(status)
                && (draft || Session.isAdmin());
        btnCancel.setEnabled(cancellable);
        btnExport.setEnabled(txId != null);
        if (txId != null && StockTransaction.CONFIRMED.equals(status) && !Session.isAdmin()) {
            btnCancel.setToolTipText("Chỉ quản trị viên được hủy phiếu đã xác nhận");
        }
    }

    private void addLine() {
        Integer pid = Item.selectedId(cboProduct);
        Product p = products.get(pid);
        if (p == null) {
            throw new AppException("Vui lòng chọn hàng hóa.");
        }
        int qty = Validator.integer(txtQty.getText(), "Số lượng");
        if (StockTransaction.ADJUST.equals(type)) {
            if (qty == 0) {
                throw new AppException("Số lượng điều chỉnh phải khác 0 (dương: tăng, âm: giảm).");
            }
        } else if (qty <= 0) {
            throw new AppException("Số lượng phải lớn hơn 0.");
        }
        if (StockTransaction.OUT.equals(type)) {
            Integer warehouseId = Item.selectedId(cboWarehouse);
            if (warehouseId == null) {
                throw new AppException("Vui lòng chọn kho trước khi thêm hàng xuất.");
            }
            int alreadyInDraft = lines.stream()
                    .filter(d -> d.productId() == p.id())
                    .mapToInt(TransactionDetail::quantity)
                    .sum();
            int requestedTotal = alreadyInDraft + qty;
            int available = inventory.available(warehouseId, p.id());
            if (requestedTotal > available) {
                throw new AppException("Không đủ tồn kho để thêm " + p.sku() + " - " + p.name()
                        + ": tồn hiện có " + available + ", số lượng sau khi gộp sẽ là " + requestedTotal
                        + ". Hãy giảm số lượng hoặc chọn kho khác.");
            }
        }
        BigDecimal price = Validator.money(txtPrice.getText().isBlank() ? "0" : txtPrice.getText(), "Đơn giá");
        String note = Validator.optional(txtLineNote.getText(), "Ghi chú dòng", 255);
        for (int i = 0; i < lines.size(); i++) {
            TransactionDetail d = lines.get(i);
            if (d.productId() == p.id()) {
                int sum = d.quantity() + qty;
                if (sum == 0 || (!StockTransaction.ADJUST.equals(type) && sum < 0)) {
                    throw new AppException("Số lượng sau khi gộp không hợp lệ.");
                }
                lines.set(i, new TransactionDetail(null, p.id(), p.sku(), p.name(), p.unit(), sum, price,
                        note != null ? note : d.lineNote()));
                renderLines();
                txtQty.setText("");
                return;
            }
        }
        lines.add(new TransactionDetail(null, p.id(), p.sku(), p.name(), p.unit(), qty, price, note));
        renderLines();
        txtQty.setText("");
        txtLineNote.setText("");
    }

    private void removeLine() {
        int row = linesTable.getSelectedRow();
        if (row < 0) {
            Ui.error(this, "Vui lòng chọn một dòng hàng để xóa.");
            return;
        }
        lines.remove(row);
        renderLines();
    }

    private void renderLines() {
        linesModel.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (TransactionDetail d : lines) {
            BigDecimal amount = d.unitPrice().multiply(BigDecimal.valueOf(d.quantity()));
            total = total.add(amount);
            linesModel.addRow(new Object[]{d.sku(), d.productName(), d.unit(), d.quantity(),
                    Ui.money(d.unitPrice()), Ui.money(amount), d.lineNote()});
        }
        lblTotal.setText("Tổng tiền: " + Ui.money(total));
    }

    private StockTransaction buildTransaction() {
        LocalDateTime date = Validator.dateTime(txtDate.getText(), "Ngày lập");
        Integer wid = Item.selectedId(cboWarehouse);
        if (wid == null) {
            throw new AppException("Vui lòng chọn kho.");
        }
        Integer supplierId = StockTransaction.IN.equals(type) ? Item.selectedId(cboSupplier) : null;
        String recipient = StockTransaction.OUT.equals(type)
                ? Validator.optional(txtRecipient.getText(), "Người nhận", 150) : null;
        String note = Validator.optional(txtNote.getText(), "Ghi chú", 500);
        return new StockTransaction(txId, null, type, date, wid, null, supplierId, null, recipient,
                StockTransaction.DRAFT, note, null, null, null, null, new ArrayList<>(lines));
    }

    private void saveDraft() {
        txId = controller.saveDraft(buildTransaction());
        changed = true;
        showTransaction(controller.get(txId));
        Ui.info(this, "Đã lưu phiếu nháp. Tồn kho chưa thay đổi.");
        updateAvailable();
    }

    private void confirmTransaction() {
        StockTransaction t = buildTransaction();
        if (!Ui.confirm(this, "Xác nhận phiếu sẽ cập nhật tồn kho và không thể xóa. Tiếp tục?")) {
            return;
        }
        txId = controller.saveDraft(t);
        changed = true;
        try {
            controller.confirm(txId);
        } catch (RuntimeException e) {
            // phieu da duoc luu o trang thai Nhap, hien lai de nguoi dung sua
            showTransaction(controller.get(txId));
            throw e;
        }
        showTransaction(controller.get(txId));
        Ui.info(this, "Đã xác nhận phiếu " + txtCode.getText() + ". Tồn kho đã được cập nhật.");
        updateAvailable();
    }

    private void cancelTransaction() {
        if (txId == null) {
            return;
        }
        String msg = StockTransaction.CONFIRMED.equals(status)
                ? "Hủy phiếu đã xác nhận sẽ hoàn tác tồn kho. Nhập lý do hủy:"
                : "Nhập lý do hủy phiếu:";
        String reason = JOptionPane.showInputDialog(this, msg, "Hủy phiếu", JOptionPane.QUESTION_MESSAGE);
        if (reason == null) {
            return;
        }
        controller.cancel(txId, reason);
        changed = true;
        showTransaction(controller.get(txId));
        Ui.info(this, "Đã hủy phiếu.");
        updateAvailable();
    }
}
