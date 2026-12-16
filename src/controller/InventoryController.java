package controller;

import model.ReportRow;
import model.StockBalance;
import service.InventoryService;

import java.time.LocalDate;
import java.util.List;

public class InventoryController {
    private final InventoryService service = new InventoryService();

    public List<StockBalance> search(Integer warehouseId, Integer categoryId, String keyword, boolean onlyLow) {
        return service.search(warehouseId, categoryId, keyword, onlyLow);
    }

    public int available(int warehouseId, int productId) {
        return service.available(warehouseId, productId);
    }

    public List<ReportRow> report(LocalDate from, LocalDate to, Integer warehouseId) {
        return service.report(from, to, warehouseId);
    }
}
