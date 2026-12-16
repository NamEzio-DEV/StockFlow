package service;

import dao.SupplierDao;
import model.Supplier;
import util.ReferencedException;
import util.Validator;

import java.util.List;

public class SupplierService {
    private final SupplierDao dao = new SupplierDao();

    public List<Supplier> search(String keyword, Boolean active) {
        return dao.search(keyword == null ? "" : keyword.trim(), active);
    }

    public void save(Integer id, String code, String name, String phone, String email, String address,
                     boolean active) {
        Supplier s = new Supplier(id,
                Validator.code(code, "Mã nhà cung cấp", 30),
                Validator.required(name, "Tên nhà cung cấp", 150),
                Validator.phone(phone, "Số điện thoại"),
                Validator.email(email, "Email"),
                Validator.optional(address, "Địa chỉ", 255),
                active);
        if (id == null) {
            dao.insert(s);
        } else {
            dao.update(s);
        }
    }

    /** @return true neu xoa han; false neu chi chuyen sang ngung hoat dong do da co phieu tham chieu. */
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
