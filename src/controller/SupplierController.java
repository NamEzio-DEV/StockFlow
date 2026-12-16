package controller;

import model.Supplier;
import service.SupplierService;

import java.util.List;

public class SupplierController {
    private final SupplierService service = new SupplierService();

    public List<Supplier> search(String keyword, Boolean active) {
        return service.search(keyword, active);
    }

    public void save(Integer id, String code, String name, String phone, String email, String address,
                     boolean active) {
        service.save(id, code, name, phone, email, address, active);
    }

    public boolean deleteOrDeactivate(int id) {
        return service.deleteOrDeactivate(id);
    }
}
