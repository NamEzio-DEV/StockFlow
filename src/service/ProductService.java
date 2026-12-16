package service;

import dao.ProductDao;
import model.Product;
import util.AppException;
import util.ReferencedException;
import util.Validator;

import java.util.List;

public class ProductService {
    private final ProductDao dao = new ProductDao();

    public List<Product> search(String keyword, Integer categoryId, Boolean active) {
        return dao.search(keyword == null ? "" : keyword.trim(), categoryId, active);
    }

    public void save(Integer id, Integer categoryId, String sku, String name, String unit, String barcode,
                     String price, String minStock, boolean active) {
        if (categoryId == null) {
            throw new AppException("Vui lòng chọn loại hàng.");
        }
        Product p = new Product(id, categoryId, null,
                Validator.code(sku, "Mã hàng", 30),
                Validator.required(name, "Tên hàng", 150),
                Validator.required(unit, "Đơn vị tính", 30),
                Validator.optional(barcode, "Mã vạch", 50),
                Validator.money(price == null || price.isBlank() ? "0" : price, "Giá tham khảo"),
                Validator.nonNegativeInt(minStock == null || minStock.isBlank() ? "0" : minStock, "Tồn tối thiểu"),
                active);
        if (id == null) {
            dao.insert(p);
        } else {
            dao.update(p);
        }
    }

    /** @return true neu xoa han; false neu chi chuyen sang ngung hoat dong do da phat sinh phieu/ton. */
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
