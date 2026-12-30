package view;

import controller.SupplierController;
import controller.TransactionController;
import controller.WarehouseController;
import model.StockTransaction;
import model.Supplier;
import model.TransactionFilter;
import model.Warehouse;
import util.Validator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Danh sach, tra cuu phieu (lich su) va diem vao lap phieu moi. */
public class TransactionPanel extends JPanel {
    private final TransactionController controller = new TransactionController();

    private final JComboBox<Item> cboType = Ui.combo(List.of(
            new Item(null, "-- Tất cả --"),
            new Item(0, "Phiếu nhập"), new Item(1, "Phiếu xuất"), new Item(2, "Điều chỉnh")));
    private static final String[] TYPE_CODES = {StockTransaction.IN, StockTransaction.OUT, StockTransaction.ADJUST};
    private final JComboBox<Item> cboStatus = Ui.combo(List.of(
            new Item(null, "-- Tất cả --"),
            new Item(0, "Nháp"), new Item(1, "Đã xác nhận"), new Item(2, "Đã hủy")));
    private static final String[] STATUS_CODES = {StockTransaction.DRAFT, StockTransaction.CONFIRMED,
            StockTransaction.CANCELLED};
    private final JTextField txtCode = new JTextField(12);
    private final JTextField txtFrom = new JTextField(9);
    private final JTextField txtTo = new JTextField(9);
    private final JTextField txtCreator = new JTextField(10);
    private final JComboBox<Item> cboWarehouse = new JComboBox<>();
    private final JComboBox<Item> cboSupplier = new JComboBox<>();

    private final DefaultTableModel model = Ui.tableModel("Mã phiếu", "Loại", "Ngày lập", "Kho",
            "NCC / Người nhận", "Trạng thái", "Người lập", "Ghi chú");
    private final JTable table = new JTable(model);
    private List<StockTransaction> rows = new ArrayList<>();

    public TransactionPanel() {
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel filters = new JPanel(new GridLayout(2, 1));
        JPanel r1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        r1.add(new JLabel("Loại:"));
        r1.add(cboType);
        r1.add(new JLabel("Mã phiếu:"));
        r1.add(txtCode);
        r1.add(new JLabel("Từ ngày:"));
        r1.add(txtFrom);
        r1.add(new JLabel("Đến ngày:"));
        r1.add(txtTo);
        r1.add(new JLabel("(dd/MM/yyyy)"));
        JPanel r2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        r2.add(new JLabel("Kho:"));
        r2.add(cboWarehouse);
        r2.add(new JLabel("Nhà cung cấp:"));
        r2.add(cboSupplier);
        r2.add(new JLabel("Người lập:"));
        r2.add(txtCreator);
        r2.add(new JLabel("Trạng thái:"));
        r2.add(cboStatus);
        JButton btnSearch = new JButton("Tìm kiếm");
        JButton btnReset = new JButton("Làm mới");
        r2.add(btnSearch);
        r2.add(btnReset);
        filters.add(r1);
        filters.add(r2);
        add(filters, BorderLayout.NORTH);

        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        JButton btnIn = new JButton("Lập phiếu nhập");
        JButton btnOut = new JButton("Lập phiếu xuất");
        JButton btnAdj = new JButton("Lập phiếu điều chỉnh");
        JButton btnOpen = new JButton("Xem / Sửa phiếu");
        JButton btnExport = new JButton("Xuất PDF");
        JButton btnDelete = new JButton("Xóa phiếu nháp");
        buttons.add(btnIn);
        buttons.add(btnOut);
        buttons.add(btnAdj);
        buttons.add(btnOpen);
        buttons.add(btnExport);
        buttons.add(btnDelete);
        add(buttons, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> refreshTable());
        btnReset.addActionListener(e -> reset());
        btnIn.addActionListener(e -> openNew(StockTransaction.IN));
        btnOut.addActionListener(e -> openNew(StockTransaction.OUT));
        btnAdj.addActionListener(e -> openNew(StockTransaction.ADJUST));
        btnOpen.addActionListener(e -> openSelected());
        btnExport.addActionListener(e -> exportSelected());
        btnDelete.addActionListener(e -> deleteSelected());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openSelected();
                }
            }
        });

        reloadLookups();
        refreshTable();
    }

    private void reloadLookups() {
        List<Warehouse> whs = Ui.load(this, () -> new WarehouseController().search("", null));
        cboWarehouse.removeAllItems();
        cboWarehouse.addItem(new Item(null, "-- Tất cả --"));
        whs.forEach(w -> cboWarehouse.addItem(new Item(w.id(), w.code() + " - " + w.name())));
        List<Supplier> sups = Ui.load(this, () -> new SupplierController().search("", null));
        cboSupplier.removeAllItems();
        cboSupplier.addItem(new Item(null, "-- Tất cả --"));
        sups.forEach(s -> cboSupplier.addItem(new Item(s.id(), s.code() + " - " + s.name())));
    }

    /** Tai lai bang phieu (goi tu ben ngoai sau khi lap phieu). */
    public void reload() {
        refreshTable();
    }

    private void reset() {
        cboType.setSelectedIndex(0);
        cboStatus.setSelectedIndex(0);
        txtCode.setText("");
        txtFrom.setText("");
        txtTo.setText("");
        txtCreator.setText("");
        reloadLookups();
        refreshTable();
    }

    private static String code(JComboBox<Item> combo, String[] codes) {
        Integer idx = Item.selectedId(combo);
        return idx == null ? null : codes[idx];
    }

    private void refreshTable() {
        TransactionFilter filter;
        try {
            filter = new TransactionFilter(code(cboType, TYPE_CODES), txtCode.getText(),
                    Validator.optionalDate(txtFrom.getText(), "Từ ngày"),
                    Validator.optionalDate(txtTo.getText(), "Đến ngày"),
                    Item.selectedId(cboWarehouse), Item.selectedId(cboSupplier), txtCreator.getText(),
                    code(cboStatus, STATUS_CODES));
            if (filter.from() != null && filter.to() != null && filter.from().isAfter(filter.to())) {
                Ui.error(this, "Từ ngày phải nhỏ hơn hoặc bằng đến ngày.");
                return;
            }
        } catch (util.AppException e) {
            Ui.error(this, e.getMessage());
            return;
        }
        rows = new ArrayList<>(Ui.load(this, () -> controller.search(filter)));
        model.setRowCount(0);
        for (StockTransaction t : rows) {
            String party = t.supplierName() != null ? t.supplierName()
                    : (t.recipientName() == null ? "" : t.recipientName());
            model.addRow(new Object[]{t.code(), StockTransaction.typeLabel(t.type()), Ui.dateTime(t.date()),
                    t.warehouseName(), party, StockTransaction.statusLabel(t.status()), t.createdByName(),
                    t.note()});
        }
    }

    private StockTransaction selected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return rows.get(table.convertRowIndexToModel(viewRow));
    }

    private void openNew(String type) {
        TransactionDialog d = new TransactionDialog(SwingUtilities.getWindowAncestor(this), type, null);
        d.setVisible(true);
        if (d.isChanged()) {
            refreshTable();
        }
    }

    private void openSelected() {
        StockTransaction t = selected();
        if (t == null) {
            Ui.error(this, "Vui lòng chọn một phiếu trong bảng.");
            return;
        }
        TransactionDialog d = new TransactionDialog(SwingUtilities.getWindowAncestor(this), t.type(), t.id());
        d.setVisible(true);
        if (d.isChanged()) {
            refreshTable();
        }
    }

    private void exportSelected() {
        StockTransaction t = selected();
        if (t == null) {
            Ui.error(this, "Vui lòng chọn một phiếu trong bảng để xuất PDF.");
            return;
        }
        Ui.run(this, () -> Ui.exportTransactionPdf(this, controller.get(t.id())));
    }

    private void deleteSelected() {
        StockTransaction t = selected();
        if (t == null) {
            Ui.error(this, "Vui lòng chọn một phiếu trong bảng.");
            return;
        }
        if (!StockTransaction.DRAFT.equals(t.status())) {
            Ui.error(this, "Chỉ xóa được phiếu Nháp. Phiếu đã xác nhận phải hủy hoặc lập phiếu điều chỉnh để giữ lịch sử.");
            return;
        }
        if (!Ui.confirm(this, "Bạn có chắc muốn xóa phiếu nháp " + t.code() + "?")) {
            return;
        }
        if (Ui.run(this, () -> controller.deleteDraft(t.id()))) {
            Ui.info(this, "Đã xóa phiếu nháp.");
            refreshTable();
        }
    }
}
