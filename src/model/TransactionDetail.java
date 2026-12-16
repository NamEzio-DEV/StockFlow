package model;

import java.math.BigDecimal;

public record TransactionDetail(Integer detailId, int productId, String sku, String productName, String unit,
                                int quantity, BigDecimal unitPrice, String lineNote) {
}
