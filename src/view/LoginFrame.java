package view;

import controller.AuthController;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

public class LoginFrame extends JFrame {
    private final AuthController auth = new AuthController();
    private final JTextField txtUser = new JTextField(18);
    private final JPasswordField txtPass = new JPasswordField(18);
    private final JButton btnLogin = new JButton("Đăng nhập");

    public LoginFrame() {
        super("Quản lý kho - Đăng nhập");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JLabel title = new JLabel("QUẢN LÝ KHO HÀNG", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setBorder(BorderFactory.createEmptyBorder(14, 10, 4, 10));
        add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new java.awt.GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        java.awt.GridBagConstraints g = new java.awt.GridBagConstraints();
        g.insets = new java.awt.Insets(4, 4, 4, 4);
        g.gridx = 0;
        g.gridy = 0;
        g.anchor = java.awt.GridBagConstraints.WEST;
        formPanel.add(new JLabel("Tên đăng nhập:"), g);
        g.gridx = 1;
        formPanel.add(txtUser, g);
        g.gridx = 0;
        g.gridy = 1;
        formPanel.add(new JLabel("Mật khẩu:"), g);
        g.gridx = 1;
        formPanel.add(txtPass, g);
        add(formPanel, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnExit = new JButton("Thoát");
        buttons.add(btnLogin);
        buttons.add(btnExit);
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(buttons, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnLogin);
        btnLogin.addActionListener(e -> doLogin());
        btnExit.addActionListener(e -> System.exit(0));

        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        String user = txtUser.getText();
        String pass = new String(txtPass.getPassword());
        btnLogin.setEnabled(false);
        try {
            if (Ui.run(this, () -> auth.login(user, pass))) {
                dispose();
                new MainFrame().setVisible(true);
            } else {
                txtPass.setText("");
                txtPass.requestFocusInWindow();
            }
        } finally {
            btnLogin.setEnabled(true);
        }
    }
}
