package view;

import controller.AuthController;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

public class ChangePasswordDialog extends JDialog {
    private final AuthController auth = new AuthController();
    private final JPasswordField txtOld = new JPasswordField(16);
    private final JPasswordField txtNew = new JPasswordField(16);
    private final JPasswordField txtConfirm = new JPasswordField(16);

    public ChangePasswordDialog(Window owner) {
        super(owner, "Đổi mật khẩu", ModalityType.APPLICATION_MODAL);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        String[] labels = {"Mật khẩu hiện tại:", "Mật khẩu mới (>= 6 ký tự):", "Nhập lại mật khẩu mới:"};
        JPasswordField[] fields = {txtOld, txtNew, txtConfirm};
        for (int i = 0; i < labels.length; i++) {
            g.gridy = i;
            g.gridx = 0;
            form.add(new JLabel(labels[i]), g);
            g.gridx = 1;
            form.add(fields[i], g);
        }
        JButton ok = new JButton("Đổi mật khẩu");
        JButton cancel = new JButton("Hủy");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.add(ok);
        buttons.add(cancel);
        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        ok.addActionListener(e -> {
            if (Ui.run(this, () -> auth.changePassword(new String(txtOld.getPassword()),
                    new String(txtNew.getPassword()), new String(txtConfirm.getPassword())))) {
                Ui.info(this, "Đổi mật khẩu thành công.");
                dispose();
            }
        });
        cancel.addActionListener(e -> dispose());
        pack();
        setLocationRelativeTo(owner);
    }
}
