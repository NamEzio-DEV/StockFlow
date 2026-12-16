package service;

import dao.WarehouseDao;
import model.Warehouse;
import util.ReferencedException;
import util.Validator;

import java.util.List;

public class WarehouseService {
    private final WarehouseDao dao = new WarehouseDao();

    public List<Warehouse> search(String keyword, Boolean active) {
        return dao.search(keyword == null ? "" : keyword.trim(), active);
    }

    public void save(Integer id, String code, String name, String address, boolean active) {
        Warehouse w = new Warehouse(id,
                Validator.code(code, "Mã kho", 30),
                Validator.required(name, "Tên kho", 150),
                Validator.optional(address, "Địa chỉ", 255),
                active);
        if (id == null) {
            dao.insert(w);
        } else {
            dao.update(w);
        }
    }

    /** @return true neu xoa han; false neu chi chuyen sang ngung hoat dong do da co phieu/ton tham chieu. */
    public boolean deleteOrDeactivate(int id) {
        try {
            dao.delete(id);
            return true;
        } catch (ReferencedException e) {
            dao.setActive(id, false);
            return false;
        }
    }
}
