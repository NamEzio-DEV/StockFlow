package view;

import controller.SupplierController;
import model.Supplier;

import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import java.util.List;

public class SupplierPanel extends CrudPanel<Supplier> {
    private final SupplierController controller = new SupplierController();
    private final JTextField txtCode = new JTextField(14);
    private final JTextField txtName = new JTextField(24);
    private final JTextField txtPhone = new JTextField(14);
    private final JTextField txtEmail = new JTextField(24);
    private final JTextField txtAddress = new JTextField(24);
    private final JCheckBox chkActive = new JCheckBox("Hoạt động", true);

    public SupplierPanel() {
        super("nhà cung cấp", "ID", "Mã", "Tên nhà cung cấp", "Điện thoại", "Email", "Địa chỉ", "Trạng thái");
        init();
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    @Override
    protected List<Supplier> load(String keyword, Boolean active) {
        return controller.search(keyword, active);
    }

    @Override
    protected Object[] toRow(Supplier s) {
        return new Object[]{s.id(), s.code(), s.name(), s.phone(), s.email(), s.address(),
                s.active() ? "Hoạt động" : "Ngừng"};
    }

    @Override
    protected JComponent buildForm() {
        return Ui.form("Thông tin nhà cung cấp",
                new String[]{"Mã (*)", "Tên (*)", "Điện thoại", "Email", "Địa chỉ", "Trạng thái"},
                new JComponent[]{txtCode, txtName, txtPhone, txtEmail, txtAddress, chkActive});
    }

    @Override
    protected void fillForm(Supplier s) {
        txtCode.setText(s.code());
        txtName.setText(s.name());
        txtPhone.setText(nz(s.phone()));
        txtEmail.setText(nz(s.email()));
        txtAddress.setText(nz(s.address()));
        chkActive.setSelected(s.active());
    }

    @Override
    protected void clearForm() {
        txtCode.setText("");
        txtName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        chkActive.setSelected(true);
    }

    @Override
    protected Integer idOf(Supplier s) {
        return s.id();
    }

    @Override
    protected void save(Integer id) {
        controller.save(id, txtCode.getText(), txtName.getText(), txtPhone.getText(), txtEmail.getText(),
                txtAddress.getText(), chkActive.isSelected());
    }

    @Override
    protected boolean delete(Supplier s) {
        return controller.deleteOrDeactivate(s.id());
    }
}
