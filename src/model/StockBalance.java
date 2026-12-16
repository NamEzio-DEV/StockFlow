package model;

public record StockBalance(int warehouseId, String warehouseName, int productId, String sku, String productName,
                           String categoryName, String unit, int quantity, int minStock) {
    public boolean isLow() {
        return quantity < minStock;
    }
}
