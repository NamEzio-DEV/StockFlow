package controller;

import model.Warehouse;
import service.WarehouseService;

import java.util.List;

public class WarehouseController {
    private final WarehouseService service = new WarehouseService();

    public List<Warehouse> search(String keyword, Boolean active) {
        return service.search(keyword, active);
    }

    public void save(Integer id, String code, String name, String address, boolean active) {
        service.save(id, code, name, address, active);
    }

    public boolean deleteOrDeactivate(int id) {
        return service.deleteOrDeactivate(id);
    }
}
