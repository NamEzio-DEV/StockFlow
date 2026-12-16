package view;

import controller.CategoryController;
import model.Category;

import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import java.util.List;

public class CategoryPanel extends CrudPanel<Category> {
    private final CategoryController controller = new CategoryController();
    private final JTextField txtName = new JTextField(20);
    private final JTextField txtDesc = new JTextField(30);
    private final JCheckBox chkActive = new JCheckBox("Hoạt động", true);

    public CategoryPanel() {
        super("loại hàng", "ID", "Tên loại hàng", "Mô tả", "Trạng thái");
        init();
    }

    @Override
    protected List<Category> load(String keyword, Boolean active) {
        return controller.search(keyword, active);
    }

    @Override
    protected Object[] toRow(Category c) {
        return new Object[]{c.id(), c.name(), c.description(), c.active() ? "Hoạt động" : "Ngừng"};
    }

    @Override
    protected JComponent buildForm() {
        return Ui.form("Thông tin loại hàng", new String[]{"Tên loại hàng (*)", "Mô tả", "Trạng thái"},
                new JComponent[]{txtName, txtDesc, chkActive});
    }

    @Override
    protected void fillForm(Category c) {
        txtName.setText(c.name());
        txtDesc.setText(c.description() == null ? "" : c.description());
        chkActive.setSelected(c.active());
    }

    @Override
    protected void clearForm() {
        txtName.setText("");
        txtDesc.setText("");
        chkActive.setSelected(true);
    }

    @Override
    protected Integer idOf(Category c) {
        return c.id();
    }

    @Override
    protected void save(Integer id) {
        controller.save(id, txtName.getText(), txtDesc.getText(), chkActive.isSelected());
    }

    @Override
    protected boolean delete(Category c) {
        return controller.deleteOrDeactivate(c.id());
    }
}
