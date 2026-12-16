package view;

import controller.CategoryController;
import controller.ProductController;
import model.Category;
import model.Product;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.util.ArrayList;
import java.util.List;

public class ProductPanel extends CrudPanel<Product> {
    private final ProductController controller = new ProductController();
    private final CategoryController categoryController = new CategoryController();

    private final JComboBox<Item> cboFilterCategory = new JComboBox<>();
    private final JComboBox<Item> cboCategory = new JComboBox<>();
    private final JTextField txtSku = new JTextField(14);
    private final JTextField txtName = new JTextField(24);
    private final JTextField txtUnit = new JTextField(10);
    private final JTextField txtBarcode = new JTextField(16);
    private final JTextField txtPrice = new JTextField(12);
    private final JTextField txtMinStock = new JTextField(8);
    private final JCheckBox chkActive = new JCheckBox("Hoạt động", true);

    public ProductPanel() {
        super("hàng hóa", "ID", "Mã hàng", "Tên hàng", "Loại hàng", "ĐVT", "Mã vạch", "Giá tham khảo",
                "Tồn tối thiểu", "Trạng thái");
        init();
        clearForm();
        Ui.rightAlign(table, 7, 8);
    }

    @Override
    protected JComponent extraFilters() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.add(new JLabel("Loại hàng:"));
        p.add(cboFilterCategory);
        return p;
    }

    @Override
    protected void resetExtraFilters() {
        if (cboFilterCategory.getItemCount() > 0) {
            cboFilterCategory.setSelectedIndex(0);
        }
    }

    @Override
    protected void reloadLookups() {
        List<Category> cats = Ui.load(this, () -> categoryController.search("", null));
        Integer filterSel = Item.selectedId(cboFilterCategory);
        Integer formSel = Item.selectedId(cboCategory);
        cboFilterCategory.removeAllItems();
        cboCategory.removeAllItems();
        cboFilterCategory.addItem(new Item(null, "-- Tất cả --"));
        for (Category c : cats) {
            cboFilterCategory.addItem(new Item(c.id(), c.name()));
            if (c.active()) {
                cboCategory.addItem(new Item(c.id(), c.name()));
            }
        }
        Item.select(cboFilterCategory, filterSel);
        if (formSel != null) {
            Item.select(cboCategory, formSel);
        }
    }

    @Override
    protected List<Product> load(String keyword, Boolean active) {
        return controller.search(keyword, Item.selectedId(cboFilterCategory), active);
    }

    @Override
    protected Object[] toRow(Product p) {
        return new Object[]{p.id(), p.sku(), p.name(), p.categoryName(), p.unit(), p.barcode(),
                Ui.money(p.defaultPrice()), p.minStock(), p.active() ? "Hoạt động" : "Ngừng"};
    }

    @Override
    protected JComponent buildForm() {
        return Ui.form("Thông tin hàng hóa",
                new String[]{"Mã hàng (*)", "Tên hàng (*)", "Loại hàng (*)", "Đơn vị tính (*)", "Mã vạch",
                        "Giá tham khảo", "Tồn tối thiểu", "Trạng thái"},
                new JComponent[]{txtSku, txtName, cboCategory, txtUnit, txtBarcode, txtPrice, txtMinStock,
                        chkActive});
    }

    @Override
    protected void fillForm(Product p) {
        txtSku.setText(p.sku());
        txtName.setText(p.name());
        // loai hang da ngung van phai chon duoc khi sua
        boolean found = false;
        for (int i = 0; i < cboCategory.getItemCount(); i++) {
            if (cboCategory.getItemAt(i).id() == p.categoryId()) {
                found = true;
                break;
            }
        }
        if (!found) {
            cboCategory.addItem(new Item(p.categoryId(), p.categoryName() + " (ngừng)"));
        }
        Item.select(cboCategory, p.categoryId());
        txtUnit.setText(p.unit());
        txtBarcode.setText(p.barcode() == null ? "" : p.barcode());
        txtPrice.setText(p.defaultPrice().toPlainString());
        txtMinStock.setText(String.valueOf(p.minStock()));
        chkActive.setSelected(p.active());
    }

    @Override
    protected void clearForm() {
        txtSku.setText("");
        txtName.setText("");
        txtUnit.setText("");
        txtBarcode.setText("");
        txtPrice.setText("0");
        txtMinStock.setText("0");
        chkActive.setSelected(true);
        if (cboCategory.getItemCount() > 0) {
            cboCategory.setSelectedIndex(0);
        }
    }

    @Override
    protected Integer idOf(Product p) {
        return p.id();
    }

    @Override
    protected void save(Integer id) {
        controller.save(id, Item.selectedId(cboCategory), txtSku.getText(), txtName.getText(), txtUnit.getText(),
                txtBarcode.getText(), txtPrice.getText(), txtMinStock.getText(), chkActive.isSelected());
    }

    @Override
    protected boolean delete(Product p) {
        return controller.deleteOrDeactivate(p.id());
    }
}
