package controller;

import model.StockTransaction;
import model.TransactionFilter;
import service.TransactionService;
import util.Session;

import java.util.List;

public class TransactionController {
    private final TransactionService service = new TransactionService();

    public List<StockTransaction> search(TransactionFilter filter) {
        return service.search(filter);
    }

    public StockTransaction get(int id) {
        return service.get(id);
    }

    public int saveDraft(StockTransaction t) {
        return service.saveDraft(t, Session.get());
    }

    /** Luu (neu can) roi xac nhan. Neu xac nhan loi, phieu van o trang thai Nhap da luu. */
    public void saveAndConfirm(StockTransaction t) {
        int id = service.saveDraft(t, Session.get());
        service.confirm(id);
    }

    public void confirm(int id) {
        service.confirm(id);
    }

    public void cancel(int id, String reason) {
        service.cancel(id, reason, Session.get());
    }

    public void deleteDraft(int id) {
        service.deleteDraft(id);
    }
}
