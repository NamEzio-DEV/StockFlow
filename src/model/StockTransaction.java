package model;

import java.time.LocalDateTime;
import java.util.List;

public record StockTransaction(Integer id, String code, String type, LocalDateTime date,
                               int warehouseId, String warehouseName,
                               Integer supplierId, String supplierName, String recipientName,
                               String status, String note,
                               Integer createdBy, String createdByName,
                               LocalDateTime createdAt, LocalDateTime confirmedAt,
                               List<TransactionDetail> details) {

    public static final String IN = "IN";
    public static final String OUT = "OUT";
    public static final String ADJUST = "ADJUST";
    public static final String DRAFT = "DRAFT";
    public static final String CONFIRMED = "CONFIRMED";
    public static final String CANCELLED = "CANCELLED";

    public static String typeLabel(String type) {
        return switch (type) {
            case IN -> "Phiếu nhập";
            case OUT -> "Phiếu xuất";
            case ADJUST -> "Điều chỉnh";
            default -> type;
        };
    }

    public static String statusLabel(String status) {
        return switch (status) {
            case DRAFT -> "Nháp";
            case CONFIRMED -> "Đã xác nhận";
            case CANCELLED -> "Đã hủy";
            default -> status;
        };
    }

    /** Luong thay doi ton cua mot dong: nhap +, xuat -, dieu chinh theo dau cua so luong. */
    public static int delta(String type, int quantity) {
        return OUT.equals(type) ? -quantity : quantity;
    }
}
