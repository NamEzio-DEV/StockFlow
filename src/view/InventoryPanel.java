package view;

import controller.CategoryController;
import controller.InventoryController;
import controller.WarehouseController;
import model.Category;
import model.StockBalance;
import model.Warehouse;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Tra cuu ton kho theo kho/hang, canh bao hang duoi muc ton toi thieu. */
public class InventoryPanel extends JPanel {
    private final InventoryController controller = new InventoryController();
    private final JComboBox<Item> cboWarehouse = new JComboBox<>();
    private final JComboBox<Item> cboCategory = new JComboBox<>();
    private final JTextField txtKeyword = new JTextField(16);
    private final JCheckBox chkLow = new JCheckBox("Chỉ hàng dưới mức tồn tối thiểu");
    private final JLabel lblSummary = new JLabel(" ");
    private final DefaultTableModel model = Ui.tableModel("Kho", "Mã hàng", "Tên hàng", "Loại hàng", "ĐVT",
            "Tồn hiện tại", "Tồn tối thiểu", "Cảnh báo");
    private final JTable table = new JTable(model);
    private List<StockBalance> rows = new ArrayList<>();

    public InventoryPanel() {
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        filters.add(new JLabel("Kho:"));
        filters.add(cboWarehouse);
        filters.add(new JLabel("Loại hàng:"));
        filters.add(cboCategory);
        filters.add(new JLabel("Từ khóa:"));
        filters.add(txtKeyword);
        filters.add(chkLow);
        JButton btnSearch = new JButton("Tra cứu");
        JButton btnReset = new JButton("Làm mới");
        filters.add(btnSearch);
        filters.add(btnReset);
        add(filters, BorderLayout.NORTH);

        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        DefaultTableCellRenderer lowRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus,
                                                           int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                setHorizontalAlignment(col == 5 || col == 6 ? RIGHT : LEFT);
                int idx = t.convertRowIndexToModel(row);
                boolean low = idx < rows.size() && rows.get(idx).isLow();
                if (!sel) {
                    c.setBackground(low ? new Color(255, 225, 225) : Color.WHITE);
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, lowRenderer);
        table.setDefaultRenderer(Integer.class, lowRenderer);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(lblSummary, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> refreshTable());
        txtKeyword.addActionListener(e -> refreshTable());
        btnReset.addActionListener(e -> {
            txtKeyword.setText("");
            chkLow.setSelected(false);
            reloadLookups();
            refreshTable();
        });
        reloadLookups();
        refreshTable();
    }

    private void reloadLookups() {
        List<Warehouse> whs = Ui.load(this, () -> new WarehouseController().search("", true));
        cboWarehouse.removeAllItems();
        cboWarehouse.addItem(new Item(null, "-- Tất cả --"));
        whs.forEach(w -> cboWarehouse.addItem(new Item(w.id(), w.code() + " - " + w.name())));
        List<Category> cats = Ui.load(this, () -> new CategoryController().search("", null));
        cboCategory.removeAllItems();
        cboCategory.addItem(new Item(null, "-- Tất cả --"));
        cats.forEach(c -> cboCategory.addItem(new Item(c.id(), c.name())));
    }

    private void refreshTable() {
        rows = new ArrayList<>(Ui.load(this, () -> controller.search(Item.selectedId(cboWarehouse),
                Item.selectedId(cboCategory), txtKeyword.getText(), chkLow.isSelected())));
        model.setRowCount(0);
        int low = 0;
        for (StockBalance b : rows) {
            if (b.isLow()) {
                low++;
            }
            model.addRow(new Object[]{b.warehouseName(), b.sku(), b.productName(), b.categoryName(), b.unit(),
                    b.quantity(), b.minStock(), b.isLow() ? "Dưới mức tối thiểu" : ""});
        }
        lblSummary.setText(rows.size() + " dòng tồn kho, " + low + " dòng dưới mức tồn tối thiểu (tô đỏ).");
    }
}
