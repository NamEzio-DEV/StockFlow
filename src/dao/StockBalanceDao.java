package dao;

import model.StockBalance;
import util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StockBalanceDao {

    /** Doc ton va khoa dong (neu co) trong transaction; 0 neu chua co dong ton. */
    public int quantityForUpdate(Connection c, int warehouseId, int productId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT quantity_on_hand FROM stock_balances WHERE warehouse_id=? AND product_id=? FOR UPDATE")) {
            ps.setInt(1, warehouseId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Dat ton moi (tao dong neu chua co). */
    public void setQuantity(Connection c, int warehouseId, int productId, int quantity) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO stock_balances (warehouse_id, product_id, quantity_on_hand) VALUES (?,?,?) "
                        + "ON DUPLICATE KEY UPDATE quantity_on_hand = VALUES(quantity_on_hand)")) {
            ps.setInt(1, warehouseId);
            ps.setInt(2, productId);
            ps.setInt(3, quantity);
            ps.executeUpdate();
        }
    }

    public int available(int warehouseId, int productId) {
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT quantity_on_hand FROM stock_balances WHERE warehouse_id=? AND product_id=?")) {
            ps.setInt(1, warehouseId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw DbConnection.translate(e);
        }
    }

    /** Tra cuu ton theo kho/loai/tu khoa; onlyLow chi lay hang duoi muc ton toi thieu. */
    public List<StockBalance> search(Integer warehouseId, Integer categoryId, String keyword, boolean onlyLow) {
        StringBuilder sql = new StringBuilder(
                "SELECT w.warehouse_id, w.warehouse_name, p.product_id, p.sku, p.product_name, c.category_name, p.unit, "
                        + "COALESCE(b.quantity_on_hand, 0) AS qty, p.min_stock "
                        + "FROM warehouses w CROSS JOIN products p "
                        + "JOIN categories c ON c.category_id = p.category_id "
                        + "LEFT JOIN stock_balances b ON b.warehouse_id = w.warehouse_id AND b.product_id = p.product_id "
                        + "WHERE w.is_active = 1 AND p.is_active = 1 AND (p.sku LIKE ? OR p.product_name LIKE ?)");
        if (warehouseId != null) {
            sql.append(" AND w.warehouse_id = ?");
        }
        if (categoryId != null) {
            sql.append(" AND p.category_id = ?");
        }
        // chi liet ke cac cap (kho, hang) da phat sinh dong ton
        sql.append(" AND b.product_id IS NOT NULL");
        if (onlyLow) {
            sql.append(" AND b.quantity_on_hand < p.min_stock");
        }
        sql.append(" ORDER BY w.warehouse_code, p.sku");
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            String k = "%" + keyword + "%";
            int i = 1;
            ps.setString(i++, k);
            ps.setString(i++, k);
            if (warehouseId != null) {
                ps.setInt(i++, warehouseId);
            }
            if (categoryId != null) {
                ps.setInt(i, categoryId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<StockBalance> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new StockBalance(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getString(4),
                            rs.getString(5), rs.getString(6), rs.getString(7), rs.getInt(8), rs.getInt(9)));
                }
                return list;
            }
        } catch (SQLException e) {
            throw DbConnection.translate(e);
        }
    }
}
