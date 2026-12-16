package view;

import util.AppException;
import util.Session;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Khung CRUD dung chung: thanh tim kiem, JTable, form nhap va cac nut Them/Sua/Xoa/Lam moi.
 * Lop con goi init() o cuoi constructor.
 */
public abstract class CrudPanel<T> extends JPanel {
    private final String[] columns;
    private final String entityName;
    protected final JTextField txtKeyword = new JTextField(18);
    protected final JComboBox<String> cboStatus =
            new JComboBox<>(new String[]{"Tất cả", "Hoạt động", "Ngừng hoạt động"});
    protected DefaultTableModel tableModel;
    protected JTable table;
    protected List<T> rows = new ArrayList<>();
    private JButton btnDelete;

    protected CrudPanel(String entityName, String... columns) {
        this.entityName = entityName;
        this.columns = columns;
    }

    // ----- cac phan lop con phai cung cap -----
    protected abstract List<T> load(String keyword, Boolean active);

    protected abstract Object[] toRow(T item);

    protected abstract JComponent buildForm();

    protected abstract void fillForm(T item);

    protected abstract void clearForm();

    protected abstract Integer idOf(T item);

    /** Doc form va luu (id null = them moi). Nem AppException neu du lieu sai. */
    protected abstract void save(Integer id);

    /** @return true neu da xoa han, false neu chi chuyen sang ngung hoat dong. */
    protected abstract boolean delete(T item);

    // ----- hook tuy chon -----
    protected JComponent extraFilters() {
        return null;
    }

    protected void reloadLookups() {
    }

    protected void resetExtraFilters() {
    }

    protected final void init() {
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        search.add(new JLabel("Từ khóa:"));
        search.add(txtKeyword);
        JComponent extra = extraFilters();
        if (extra != null) {
            search.add(extra);
        }
        search.add(new JLabel("Trạng thái:"));
        search.add(cboStatus);
        JButton btnSearch = new JButton("Tìm kiếm");
        JButton btnRefresh = new JButton("Làm mới");
        search.add(btnSearch);
        search.add(btnRefresh);
        add(search, BorderLayout.NORTH);

        tableModel = Ui.tableModel(columns);
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(6, 6));
        south.add(buildForm(), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        JButton btnAdd = new JButton("Thêm");
        JButton btnEdit = new JButton("Sửa");
        btnDelete = new JButton("Xóa");
        JButton btnClear = new JButton("Nhập lại");
        buttons.add(btnAdd);
        buttons.add(btnEdit);
        buttons.add(btnDelete);
        buttons.add(btnClear);
        south.add(buttons, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        btnDelete.setEnabled(Session.isAdmin());
        if (!Session.isAdmin()) {
            btnDelete.setToolTipText("Chỉ quản trị viên được xóa");
        }

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                T item = selectedItem();
                if (item != null) {
                    fillForm(item);
                }
            }
        });
        btnSearch.addActionListener(e -> refreshTable());
        txtKeyword.addActionListener(e -> refreshTable());
        btnRefresh.addActionListener(e -> {
            txtKeyword.setText("");
            cboStatus.setSelectedIndex(0);
            resetExtraFilters();
            reloadLookups();
            clearForm();
            refreshTable();
        });
        btnClear.addActionListener(e -> {
            table.clearSelection();
            clearForm();
        });
        btnAdd.addActionListener(e -> {
            if (Ui.run(this, () -> save(null))) {
                Ui.info(this, "Đã thêm " + entityName + " mới.");
                afterChange();
            }
        });
        btnEdit.addActionListener(e -> {
            T item = selectedItem();
            if (item == null) {
                Ui.error(this, "Vui lòng chọn một dòng trong bảng để sửa.");
                return;
            }
            if (Ui.run(this, () -> save(idOf(item)))) {
                Ui.info(this, "Đã cập nhật " + entityName + ".");
                afterChange();
            }
        });
        btnDelete.addActionListener(e -> {
            T item = selectedItem();
            if (item == null) {
                Ui.error(this, "Vui lòng chọn một dòng trong bảng để xóa.");
                return;
            }
            if (!Ui.confirm(this, "Bạn có chắc muốn xóa " + entityName + " đã chọn?")) {
                return;
            }
            boolean[] deleted = new boolean[1];
            if (Ui.run(this, () -> deleted[0] = delete(item))) {
                Ui.info(this, deleted[0] ? "Đã xóa " + entityName + "."
                        : "Bản ghi đã được sử dụng nên được chuyển sang trạng thái Ngừng hoạt động.");
                afterChange();
            }
        });

        reloadLookups();
        refreshTable();
    }

    private void afterChange() {
        clearForm();
        reloadLookups();
        refreshTable();
    }

    protected T selectedItem() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int idx = table.convertRowIndexToModel(viewRow);
        return idx >= 0 && idx < rows.size() ? rows.get(idx) : null;
    }

    protected Boolean statusFilter() {
        return switch (cboStatus.getSelectedIndex()) {
            case 1 -> Boolean.TRUE;
            case 2 -> Boolean.FALSE;
            default -> null;
        };
    }

    protected final void refreshTable() {
        rows = new ArrayList<>(Ui.load(this, () -> load(txtKeyword.getText().trim(), statusFilter())));
        tableModel.setRowCount(0);
        for (T item : rows) {
            tableModel.addRow(toRow(item));
        }
    }

    /** Tien ich cho lop con: nem loi neu thieu chon. */
    protected static void require(boolean ok, String message) {
        if (!ok) {
            throw new AppException(message);
        }
    }
}
