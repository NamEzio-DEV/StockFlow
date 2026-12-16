package view;

import controller.InventoryController;
import controller.WarehouseController;
import model.ReportRow;
import model.Warehouse;
import util.AppException;
import util.Validator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;

/** Bao cao nhap/xuat/ton theo khoang thoi gian va kho (chi tinh phieu da xac nhan). */
public class ReportPanel extends JPanel {
    private final InventoryController controller = new InventoryController();
    private final JTextField txtFrom = new JTextField(LocalDate.now().withDayOfMonth(1).format(Validator.DATE), 9);
    private final JTextField txtTo = new JTextField(LocalDate.now().format(Validator.DATE), 9);
    private final JComboBox<Item> cboWarehouse = new JComboBox<>();
    private final JLabel lblSummary = new JLabel(" ");
    private final DefaultTableModel model = Ui.tableModel("Mã hàng", "Tên hàng", "ĐVT", "Tồn đầu kỳ", "Nhập",
            "Xuất", "Điều chỉnh", "Tồn cuối kỳ");
    private final JTable table = new JTable(model);

    public ReportPanel() {
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        filters.add(new JLabel("Từ ngày:"));
        filters.add(txtFrom);
        filters.add(new JLabel("Đến ngày:"));
        filters.add(txtTo);
        filters.add(new JLabel("Kho:"));
        filters.add(cboWarehouse);
        JButton btnRun = new JButton("Xem báo cáo");
        filters.add(btnRun);
        add(filters, BorderLayout.NORTH);

        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        Ui.rightAlign(table, 3, 4, 5, 6, 7);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(lblSummary, BorderLayout.SOUTH);

        btnRun.addActionListener(e -> run());
        reloadLookups();
        run();
    }

    private void reloadLookups() {
        List<Warehouse> whs = Ui.load(this, () -> new WarehouseController().search("", null));
        cboWarehouse.removeAllItems();
        cboWarehouse.addItem(new Item(null, "-- Tất cả kho --"));
        whs.forEach(w -> cboWarehouse.addItem(new Item(w.id(), w.code() + " - " + w.name())));
    }

    private void run() {
        List<ReportRow> data;
        try {
            LocalDate from = Validator.date(txtFrom.getText(), "Từ ngày");
            LocalDate to = Validator.date(txtTo.getText(), "Đến ngày");
            data = controller.report(from, to, Item.selectedId(cboWarehouse));
        } catch (AppException e) {
            Ui.error(this, e.getMessage());
            return;
        } catch (RuntimeException e) {
            e.printStackTrace();
            Ui.error(this, "Đã xảy ra lỗi không mong muốn: " + e.getMessage());
            return;
        }
        model.setRowCount(0);
        long in = 0;
        long out = 0;
        for (ReportRow r : data) {
            if (r.opening() == 0 && r.totalIn() == 0 && r.totalOut() == 0 && r.adjust() == 0) {
                continue;
            }
            in += r.totalIn();
            out += r.totalOut();
            model.addRow(new Object[]{r.sku(), r.productName(), r.unit(), Ui.number(r.opening()),
                    Ui.number(r.totalIn()), Ui.number(r.totalOut()), Ui.number(r.adjust()),
                    Ui.number(r.closing())});
        }
        lblSummary.setText("Tổng nhập: " + Ui.number(in) + "   |   Tổng xuất: " + Ui.number(out)
                + "   (chỉ tính phiếu đã xác nhận)");
    }
}
