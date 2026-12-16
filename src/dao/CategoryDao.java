package dao;

import model.Category;
import util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDao {

    public List<Category> search(String keyword, Boolean active) {
        StringBuilder sql = new StringBuilder(
                "SELECT category_id, category_name, description, is_active FROM categories WHERE category_name LIKE ?");
        if (active != null) {
            sql.append(" AND is_active = ?");
        }
        sql.append(" ORDER BY category_name");
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            ps.setString(1, "%" + keyword + "%");
            if (active != null) {
                ps.setBoolean(2, active);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Category> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new Category(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getBoolean(4)));
                }
                return list;
            }
        } catch (SQLException e) {
            throw DbConnection.translate(e);
        }
    }

    public void insert(Category x) {
        exec("INSERT INTO categories (category_name, description, is_active) VALUES (?,?,?)",
                x.name(), x.description(), x.active());
    }

    public void update(Category x) {
        exec("UPDATE categories SET category_name=?, description=?, is_active=? WHERE category_id=?",
                x.name(), x.description(), x.active(), x.id());
    }

    public void delete(int id) {
        exec("DELETE FROM categories WHERE category_id=?", id);
    }

    public void setActive(int id, boolean active) {
        exec("UPDATE categories SET is_active=? WHERE category_id=?", active, id);
    }

    private void exec(String sql, Object... params) {
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            if (ps.executeUpdate() == 0) {
                throw new util.AppException("Không tìm thấy bản ghi (có thể đã bị xóa).");
            }
        } catch (SQLException e) {
            throw DbConnection.translate(e);
        }
    }
}
