package org.example.ecommerce.Service;

import org.example.ecommerce.Model.Category;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CategoryService {

    private final ArrayList<Category> categories = new ArrayList<>();

    public ArrayList<Category> getCategories() {
        return categories;
    }

    // false -> id already exists
    public boolean addCategory(Category category) {
        if (getCategoryById(category.getId()) != null) {
            return false;
        }
        categories.add(category);
        return true;
    }

    public boolean updateCategory(String id, Category category) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId().equalsIgnoreCase(id)) {
                categories.set(i, category);
                return true;
            }
        }
        return false;
    }

    public boolean deleteCategory(String id) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId().equalsIgnoreCase(id)) {
                categories.remove(i);
                return true;
            }
        }
        return false;
    }

    // used by ProductService to check that the category exists
    public Category getCategoryById(String id) {
        for (Category category : categories) {
            if (category.getId().equalsIgnoreCase(id)) {
                return category;
            }
        }
        return null;
    }
}
