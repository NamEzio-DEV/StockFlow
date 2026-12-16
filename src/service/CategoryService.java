package service;

import dao.CategoryDao;
import model.Category;
import util.ReferencedException;
import util.Validator;

import java.util.List;

public class CategoryService {
    private final CategoryDao dao = new CategoryDao();

    public List<Category> search(String keyword, Boolean active) {
        return dao.search(keyword == null ? "" : keyword.trim(), active);
    }

    public void save(Integer id, String name, String description, boolean active) {
        Category c = new Category(id,
                Validator.required(name, "Tên loại hàng", 100),
                Validator.optional(description, "Mô tả", 255),
                active);
        if (id == null) {
            dao.insert(c);
        } else {
            dao.update(c);
        }
    }

    /** @return true neu da xoa han; false neu dang duoc su dung nen chi chuyen sang ngung hoat dong. */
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
