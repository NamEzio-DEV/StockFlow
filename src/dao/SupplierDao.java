package dao;

import model.Supplier;
import util.AppException;
import util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SupplierDao {

    public List<Supplier> search(String keyword, Boolean active) {
        StringBuilder sql = new StringBuilder(
                "SELECT supplier_id, supplier_code, supplier_name, phone, email, address, is_active FROM suppliers "
                        + "WHERE (supplier_code LIKE ? OR supplier_name LIKE ?)");
        if (active != null) {
            sql.append(" AND is_active = ?");
        }
        sql.append(" ORDER BY supplier_code");
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            String k = "%" + keyword + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            if (active != null) {
                ps.setBoolean(3, active);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Supplier> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new Supplier(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                            rs.getString(5), rs.getString(6), rs.getBoolean(7)));
                }
                return list;
            }
        } catch (SQLException e) {
            throw DbConnection.translate(e);
        }
    }

    public void insert(Supplier x) {
        exec("INSERT INTO suppliers (supplier_code, supplier_name, phone, email, address, is_active) VALUES (?,?,?,?,?,?)",
                x.code(), x.name(), x.phone(), x.email(), x.address(), x.active());
    }

    public void update(Supplier x) {
        exec("UPDATE suppliers SET supplier_code=?, supplier_name=?, phone=?, email=?, address=?, is_active=? "
                        + "WHERE supplier_id=?",
                x.code(), x.name(), x.phone(), x.email(), x.address(), x.active(), x.id());
    }

    public void delete(int id) {
        exec("DELETE FROM suppliers WHERE supplier_id=?", id);
    }

    public void setActive(int id, boolean active) {
        exec("UPDATE suppliers SET is_active=? WHERE supplier_id=?", active, id);
    }

    private void exec(String sql, Object... params) {
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            if (ps.executeUpdate() == 0) {
                throw new AppException("Không tìm thấy bản ghi (có thể đã bị xóa).");
            }
        } catch (SQLException e) {
            throw DbConnection.translate(e);
        }
    }
}
