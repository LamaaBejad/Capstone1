package org.example.ecommerce.Service;

import lombok.RequiredArgsConstructor;
import org.example.ecommerce.Model.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final CategoryService categoryService;

    private final ArrayList<Product> products = new ArrayList<>();

    public ArrayList<Product> getProducts() {
        return products;
    }

    // 0 -> added | 1 -> category not found | 2 -> id already exists
    public int addProduct(Product product) {
        if (categoryService.getCategoryById(product.getCategoryId()) == null) {
            return 1;
        }
        if (getProductById(product.getId()) != null) {
            return 2;
        }
        products.add(product);
        return 0;
    }

    // 0 -> updated | 1 -> product not found | 2 -> category not found
    public int updateProduct(String id, Product product) {
        if (categoryService.getCategoryById(product.getCategoryId()) == null) {
            return 2;
        }
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equalsIgnoreCase(id)) {
                products.set(i, product);
                return 0;
            }
        }
        return 1;
    }

    public boolean deleteProduct(String id) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equalsIgnoreCase(id)) {
                products.remove(i);
                return true;
            }
        }
        return false;
    }

    // used by MerchantStockService and UserService to check that the product exists
    public Product getProductById(String id) {
        for (Product product : products) {
            if (product.getId().equalsIgnoreCase(id)) {
                return product;
            }
        }
        return null;
    }

    // ===== Extra 5: cheaper products in the same category | null -> product not found =====
    public ArrayList<Product> getCheaperAlternatives(String productId) {
        Product product = getProductById(productId);
        if (product == null) {
            return null;
        }
        ArrayList<Product> result = new ArrayList<>();
        for (Product p : products) {
            if (p.getCategoryId().equalsIgnoreCase(product.getCategoryId())
                    && p.getPrice() < product.getPrice()) {
                result.add(p);
            }
        }
        result.sort(Comparator.comparing(Product::getPrice)); // cheapest first
        return result;
    }
}
