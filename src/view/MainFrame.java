package view;

import controller.AuthController;
import model.StockTransaction;
import model.User;
import util.Session;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JToolBar;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Font;

public class MainFrame extends JFrame {
    private final AuthController auth = new AuthController();
    private final TransactionPanel transactionPanel = new TransactionPanel();

    public MainFrame() {
        super("Quản lý kho hàng");
        User user = Session.get();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Menu
        JMenuBar bar = new JMenuBar();
        JMenu system = new JMenu("Hệ thống");
        JMenuItem miPassword = new JMenuItem("Đổi mật khẩu");
        JMenuItem miLogout = new JMenuItem("Đăng xuất");
        JMenuItem miExit = new JMenuItem("Thoát");
        system.add(miPassword);
        system.add(miLogout);
        system.addSeparator();
        system.add(miExit);
        bar.add(system);
        setJMenuBar(bar);
        miPassword.addActionListener(e -> new ChangePasswordDialog(this).setVisible(true));
        miLogout.addActionListener(e -> {
            if (Ui.confirm(this, "Bạn có chắc muốn đăng xuất?")) {
                auth.logout();
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
        miExit.addActionListener(e -> System.exit(0));

        // Tieu de + toolbar + thong tin nguoi dung
        JPanel top = new JPanel(new BorderLayout());
        JLabel title = new JLabel("  QUẢN LÝ KHO HÀNG", SwingConstants.LEFT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        top.add(title, BorderLayout.WEST);
        JLabel who = new JLabel("Người dùng: " + user.fullName() + " (" + user.username() + ", "
                + ("ADMIN".equals(user.roleName()) ? "Quản trị" : "Nhân viên") + ")  ");
        top.add(who, BorderLayout.EAST);

        JToolBar tool = new JToolBar();
        tool.setFloatable(false);
        JButton btnIn = new JButton("Lập phiếu nhập");
        JButton btnOut = new JButton("Lập phiếu xuất");
        JButton btnAdj = new JButton("Điều chỉnh / Kiểm kê");
        tool.add(btnIn);
        tool.add(btnOut);
        tool.add(btnAdj);
        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(tool, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Hàng hóa", new ProductPanel());
        tabs.addTab("Loại hàng", new CategoryPanel());
        tabs.addTab("Nhà cung cấp", new SupplierPanel());
        tabs.addTab("Kho", new WarehousePanel());
        tabs.addTab("Phiếu nhập/xuất", transactionPanel);
        InventoryPanel inventory = new InventoryPanel();
        tabs.addTab("Tồn kho", inventory);
        tabs.addTab("Báo cáo", new ReportPanel());
        add(tabs, BorderLayout.CENTER);

        int txTab = tabs.indexOfComponent(transactionPanel);
        btnIn.addActionListener(e -> openDialog(StockTransaction.IN, tabs, txTab));
        btnOut.addActionListener(e -> openDialog(StockTransaction.OUT, tabs, txTab));
        btnAdj.addActionListener(e -> openDialog(StockTransaction.ADJUST, tabs, txTab));
    }

    private void openDialog(String type, JTabbedPane tabs, int txTab) {
        tabs.setSelectedIndex(txTab);
        TransactionDialog d = new TransactionDialog(this, type, null);
        d.setVisible(true);
        if (d.isChanged()) {
            transactionPanel.reload();
        }
    }
}
