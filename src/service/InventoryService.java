package service;

import dao.ReportDao;
import dao.StockBalanceDao;
import model.ReportRow;
import model.StockBalance;
import util.AppException;

import java.time.LocalDate;
import java.util.List;

public class InventoryService {
    private final StockBalanceDao balanceDao = new StockBalanceDao();
    private final ReportDao reportDao = new ReportDao();

    public List<StockBalance> search(Integer warehouseId, Integer categoryId, String keyword, boolean onlyLow) {
        return balanceDao.search(warehouseId, categoryId, keyword == null ? "" : keyword.trim(), onlyLow);
    }

    public int available(int warehouseId, int productId) {
        return balanceDao.available(warehouseId, productId);
    }

    public List<ReportRow> report(LocalDate from, LocalDate to, Integer warehouseId) {
        if (from == null || to == null) {
            throw new AppException("Vui lòng nhập đầy đủ khoảng thời gian.");
        }
        if (from.isAfter(to)) {
            throw new AppException("Từ ngày phải nhỏ hơn hoặc bằng đến ngày.");
        }
        return reportDao.summary(from, to, warehouseId);
    }
}
