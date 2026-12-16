package controller;

import model.Category;
import service.CategoryService;

import java.util.List;

public class CategoryController {
    private final CategoryService service = new CategoryService();

    public List<Category> search(String keyword, Boolean active) {
        return service.search(keyword, active);
    }

    public void save(Integer id, String name, String description, boolean active) {
        service.save(id, name, description, active);
    }

    public boolean deleteOrDeactivate(int id) {
        return service.deleteOrDeactivate(id);
    }
}
