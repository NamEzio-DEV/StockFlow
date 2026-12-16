package dao;

import model.ReportRow;
import util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportDao {

    /**
     * Tong hop nhap/xuat/dieu chinh cua cac phieu DA XAC NHAN trong [from, to], kem ton dau ky.
     * warehouseId = null: tat ca cac kho.
     */
    public List<ReportRow> summary(LocalDate from, LocalDate to, Integer warehouseId) {
        Timestamp start = Timestamp.valueOf(from.atStartOfDay());
        Timestamp end = Timestamp.valueOf(to.plusDays(1).atStartOfDay());
        String sql = "SELECT p.sku, p.product_name, p.unit, "
                + "COALESCE(SUM(CASE WHEN t.transaction_date < ? THEN "
                + "  CASE t.transaction_type WHEN 'OUT' THEN -d.quantity ELSE d.quantity END END), 0) AS opening, "
                + "COALESCE(SUM(CASE WHEN t.transaction_date >= ? AND t.transaction_date < ? AND t.transaction_type='IN' "
                + "  THEN d.quantity END), 0) AS qin, "
                + "COALESCE(SUM(CASE WHEN t.transaction_date >= ? AND t.transaction_date < ? AND t.transaction_type='OUT' "
                + "  THEN d.quantity END), 0) AS qout, "
                + "COALESCE(SUM(CASE WHEN t.transaction_date >= ? AND t.transaction_date < ? AND t.transaction_type='ADJUST' "
                + "  THEN d.quantity END), 0) AS adj "
                + "FROM products p "
                + "LEFT JOIN stock_transaction_details d ON d.product_id = p.product_id "
                + "LEFT JOIN stock_transactions t ON t.transaction_id = d.transaction_id AND t.status = 'CONFIRMED'"
                + (warehouseId != null ? " AND t.warehouse_id = ?" : "")
                + " GROUP BY p.product_id, p.sku, p.product_name, p.unit ORDER BY p.sku";
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            ps.setTimestamp(i++, start);
            ps.setTimestamp(i++, start);
            ps.setTimestamp(i++, end);
            ps.setTimestamp(i++, start);
            ps.setTimestamp(i++, end);
            ps.setTimestamp(i++, start);
            ps.setTimestamp(i++, end);
            if (warehouseId != null) {
                ps.setInt(i, warehouseId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<ReportRow> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new ReportRow(rs.getString(1), rs.getString(2), rs.getString(3),
                            rs.getLong(4), rs.getLong(5), rs.getLong(6), rs.getLong(7)));
                }
                return list;
            }
        } catch (SQLException e) {
            throw DbConnection.translate(e);
        }
    }
}
