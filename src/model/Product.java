package model;

import java.math.BigDecimal;

public record Product(Integer id, int categoryId, String categoryName, String sku, String name, String unit,
                      String barcode, BigDecimal defaultPrice, int minStock, boolean active) {
}
