package controller;

import model.Product;
import service.ProductService;

import java.util.List;

public class ProductController {
    private final ProductService service = new ProductService();

    public List<Product> search(String keyword, Integer categoryId, Boolean active) {
        return service.search(keyword, categoryId, active);
    }

    public void save(Integer id, Integer categoryId, String sku, String name, String unit, String barcode,
                     String price, String minStock, boolean active) {
        service.save(id, categoryId, sku, name, unit, barcode, price, minStock, active);
    }

    public boolean deleteOrDeactivate(int id) {
        return service.deleteOrDeactivate(id);
    }
}
