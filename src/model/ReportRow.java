package model;

public record ReportRow(String sku, String productName, String unit,
                        long opening, long totalIn, long totalOut, long adjust) {
    public long closing() {
        return opening + totalIn - totalOut + adjust;
    }
}
