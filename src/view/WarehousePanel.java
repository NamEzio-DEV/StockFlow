package view;

import controller.WarehouseController;
import model.Warehouse;

import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import java.util.List;

public class WarehousePanel extends CrudPanel<Warehouse> {
    private final WarehouseController controller = new WarehouseController();
    private final JTextField txtCode = new JTextField(14);
    private final JTextField txtName = new JTextField(24);
    private final JTextField txtAddress = new JTextField(30);
    private final JCheckBox chkActive = new JCheckBox("Hoạt động", true);

    public WarehousePanel() {
        super("kho", "ID", "Mã kho", "Tên kho", "Địa chỉ", "Trạng thái");
        init();
    }

    @Override
    protected List<Warehouse> load(String keyword, Boolean active) {
        return controller.search(keyword, active);
    }

    @Override
    protected Object[] toRow(Warehouse w) {
        return new Object[]{w.id(), w.code(), w.name(), w.address(), w.active() ? "Hoạt động" : "Ngừng"};
    }

    @Override
    protected JComponent buildForm() {
        return Ui.form("Thông tin kho", new String[]{"Mã kho (*)", "Tên kho (*)", "Địa chỉ", "Trạng thái"},
                new JComponent[]{txtCode, txtName, txtAddress, chkActive});
    }

    @Override
    protected void fillForm(Warehouse w) {
        txtCode.setText(w.code());
        txtName.setText(w.name());
        txtAddress.setText(w.address() == null ? "" : w.address());
        chkActive.setSelected(w.active());
    }

    @Override
    protected void clearForm() {
        txtCode.setText("");
        txtName.setText("");
        txtAddress.setText("");
        chkActive.setSelected(true);
    }

    @Override
    protected Integer idOf(Warehouse w) {
        return w.id();
    }

    @Override
    protected void save(Integer id) {
        controller.save(id, txtCode.getText(), txtName.getText(), txtAddress.getText(), chkActive.isSelected());
    }

    @Override
    protected boolean delete(Warehouse w) {
        return controller.deleteOrDeactivate(w.id());
    }
}
