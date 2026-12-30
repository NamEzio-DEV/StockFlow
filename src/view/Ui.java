package view;

import model.StockTransaction;
import util.AppException;
import util.TransactionPdfExporter;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Path;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/** Tien ich giao dien dung chung. */
public final class Ui {
    private static final DecimalFormat MONEY =
            new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.GERMANY));

    private Ui() {
    }

    public static String money(BigDecimal v) {
        return v == null ? "" : MONEY.format(v);
    }

    public static String number(long v) {
        return MONEY.format(v);
    }

    public static String dateTime(LocalDateTime t) {
        return t == null ? "" : t.format(util.Validator.DATE_TIME);
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Xác nhận", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static void exportTransactionPdf(Component parent, StockTransaction transaction) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Lưu phiếu PDF để in");
        chooser.setFileFilter(new FileNameExtensionFilter("Tệp PDF (*.pdf)", "pdf"));
        String code = transaction.code() == null ? "phieu-kho" : transaction.code();
        chooser.setSelectedFile(new java.io.File(code + ".pdf"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        Path path = chooser.getSelectedFile().toPath();
        if (!path.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf")) {
            path = path.resolveSibling(path.getFileName() + ".pdf");
        }
        if (java.nio.file.Files.exists(path)
                && !confirm(parent, "Tệp đã tồn tại. Bạn có muốn ghi đè không?")) return;
        try {
            TransactionPdfExporter.export(transaction, path);
            info(parent, "Đã xuất phiếu PDF: " + path.toAbsolutePath());
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            error(parent, "Không thể xuất phiếu PDF: " + e.getMessage());
        }
    }

    /** Chay hanh dong, hien loi thay vi de ung dung dung dot ngot. @return true neu khong loi. */
    public static boolean run(Component parent, Runnable action) {
        try {
            action.run();
            return true;
        } catch (AppException e) {
            error(parent, e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            error(parent, "Đã xảy ra lỗi không mong muốn: " + e.getMessage());
        }
        return false;
    }

    /** Tai du lieu an toan: loi -> thong bao va tra ve danh sach rong. */
    public static <T> List<T> load(Component parent, Supplier<List<T>> loader) {
        try {
            return loader.get();
        } catch (AppException e) {
            error(parent, e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            error(parent, "Đã xảy ra lỗi không mong muốn: " + e.getMessage());
        }
        return List.of();
    }

    public static DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void rightAlign(JTable table, int... columns) {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(JLabel.RIGHT);
        for (int c : columns) {
            table.getColumnModel().getColumn(c).setCellRenderer(r);
        }
    }

    public static JComboBox<Item> combo(List<Item> items) {
        JComboBox<Item> c = new JComboBox<>();
        items.forEach(c::addItem);
        return c;
    }

    /** Luoi nhan + o nhap, moi hang hai cap (nhan, o). */
    public static JPanel form(String title, String[] labels, JComponent[] fields) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 6, 3, 6);
        g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labels.length; i++) {
            int row = i / 2;
            int col = (i % 2) * 2;
            g.gridy = row;
            g.gridx = col;
            g.weightx = 0;
            g.fill = GridBagConstraints.NONE;
            p.add(new JLabel(labels[i]), g);
            g.gridx = col + 1;
            g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            p.add(fields[i], g);
        }
        return p;
    }
}
