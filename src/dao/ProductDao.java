package dao;

import model.Product;
import util.AppException;
import util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {
    private static final String SELECT =
            "SELECT p.product_id, p.category_id, c.category_name, p.sku, p.product_name, p.unit, p.barcode, "
                    + "p.default_price, p.min_stock, p.is_active "
                    + "FROM products p JOIN categories c ON c.category_id = p.category_id ";

    public List<Product> search(String keyword, Integer categoryId, Boolean active) {
        StringBuilder sql = new StringBuilder(SELECT)
                .append("WHERE (p.sku LIKE ? OR p.product_name LIKE ? OR p.barcode LIKE ?)");
        if (categoryId != null) {
            sql.append(" AND p.category_id = ?");
        }
        if (active != null) {
            sql.append(" AND p.is_active = ?");
        }
        sql.append(" ORDER BY p.sku");
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            String k = "%" + keyword + "%";
            int i = 1;
            ps.setString(i++, k);
            ps.setString(i++, k);
            ps.setString(i++, k);
            if (categoryId != null) {
                ps.setInt(i++, categoryId);
            }
            if (active != null) {
                ps.setBoolean(i, active);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new Product(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4),
                            rs.getString(5), rs.getString(6), rs.getString(7), rs.getBigDecimal(8),
                            rs.getInt(9), rs.getBoolean(10)));
                }
                return list;
            }
        } catch (SQLException e) {
            throw DbConnection.translate(e);
        }
    }

    public void insert(Product x) {
        exec("INSERT INTO products (category_id, sku, product_name, unit, barcode, default_price, min_stock, is_active) "
                        + "VALUES (?,?,?,?,?,?,?,?)",
                x.categoryId(), x.sku(), x.name(), x.unit(), x.barcode(), x.defaultPrice(), x.minStock(), x.active());
    }

    public void update(Product x) {
        exec("UPDATE products SET category_id=?, sku=?, product_name=?, unit=?, barcode=?, default_price=?, "
                        + "min_stock=?, is_active=? WHERE product_id=?",
                x.categoryId(), x.sku(), x.name(), x.unit(), x.barcode(), x.defaultPrice(), x.minStock(),
                x.active(), x.id());
    }

    public void delete(int id) {
        exec("DELETE FROM products WHERE product_id=?", id);
    }

    public void setActive(int id, boolean active) {
        exec("UPDATE products SET is_active=? WHERE product_id=?", active, id);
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
