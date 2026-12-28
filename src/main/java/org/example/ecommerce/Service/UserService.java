package org.example.ecommerce.Service;

import lombok.RequiredArgsConstructor;
import org.example.ecommerce.Model.MerchantStock;
import org.example.ecommerce.Model.Product;
import org.example.ecommerce.Model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class UserService {

    private final ProductService productService;
    private final MerchantService merchantService;
    private final MerchantStockService merchantStockService;

    private final ArrayList<User> users = new ArrayList<>();

    public ArrayList<User> getUsers() {
        return users;
    }

    public boolean addUser(User user) {
        if (getUserById(user.getId()) != null) {
            return false;
        }
        users.add(user);
        return true;
    }

    public boolean updateUser(String id, User user) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equalsIgnoreCase(id)) {
                users.set(i, user);
                return true;
            }
        }
        return false;
    }

    public boolean deleteUser(String id) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equalsIgnoreCase(id)) {
                users.remove(i);
                return true;
            }
        }
        return false;
    }

    public User getUserById(String id) {
        for (User user : users) {
            if (user.getId().equalsIgnoreCase(id)) {
                return user;
            }
        }
        return null;
    }

    public int buyProduct(String userId, String productId, String merchantId) {
        User user = getUserById(userId);
        if (user == null) {
            return 1;
        }
        Product product = productService.getProductById(productId);
        if (product == null) {
            return 2;
        }
        if (merchantService.getMerchantById(merchantId) == null) {
            return 3;
        }
        MerchantStock ms = merchantStockService.getStock(productId, merchantId);
        if (ms == null) {
            return 4;
        }
        if (ms.getStock() <= 0) {
            return 5;
        }
        if (user.getBalance() < product.getPrice()) {
            return 6;
        }
        ms.setStock(ms.getStock() - 1);
        user.setBalance(user.getBalance() - product.getPrice());
        return 0;
    }

    public ArrayList<Product> getAffordableProducts(String userId) {
        User user = getUserById(userId);
        if (user == null) {
            return null;
        }
        ArrayList<Product> result = new ArrayList<>();
        for (Product product : productService.getProducts()) {
            if (product.getPrice() <= user.getBalance()) {
                result.add(product);
            }
        }
        return result;
    }

    public int smartPricing(String adminId, String productId) {
        User admin = getUserById(adminId);
        if (admin == null) {
            return 1;
        }
        if (!admin.getRole().equals("Admin")) {
            return 2;
        }
        Product product = productService.getProductById(productId);
        if (product == null) {
            return 3;
        }
        int totalStock = 0;
        boolean isSold = false;
        for (MerchantStock ms : merchantStockService.getMerchantStocks()) {
            if (ms.getProductId().equalsIgnoreCase(productId)) {
                totalStock += ms.getStock();
                isSold = true;
            }
        }
        if (!isSold) {
            return 4;
        }
        if (totalStock < 10) {
            product.setPrice(product.getPrice() * 1.10);
            return 5;
        }
        if (totalStock > 50) {
            product.setPrice(product.getPrice() * 0.90);
            return 6;
        }
        return 7;
    }

    public int buyQuantity(String userId, String productId, String merchantId, Integer quantity) {
        User user = getUserById(userId);
        if (user == null) {
            return 1;
        }
        Product product = productService.getProductById(productId);
        if (product == null) {
            return 2;
        }
        if (merchantService.getMerchantById(merchantId) == null) {
            return 3;
        }
        MerchantStock ms = merchantStockService.getStock(productId, merchantId);
        if (ms == null) {
            return 4;
        }
        if (ms.getStock() < quantity) {
            return 5;
        }
        double total = product.getPrice() * quantity;
        boolean hasDiscount = quantity >= 5;
        if (hasDiscount) {
            total = total * 0.90;
        }
        if (user.getBalance() < total) {
            return 6;
        }
        ms.setStock(ms.getStock() - quantity);
        user.setBalance(user.getBalance() - total);
        if (hasDiscount) {
            return 7;
        }
        return 0;
    }

    public int studentBuy(String userId, String productId, String merchantId) {
        User user = getUserById(userId);
        if (user == null) {
            return 1;
        }
        Product product = productService.getProductById(productId);
        if (product == null) {
            return 2;
        }
        if (merchantService.getMerchantById(merchantId) == null) {
            return 3;
        }
        MerchantStock ms = merchantStockService.getStock(productId, merchantId);
        if (ms == null) {
            return 4;
        }
        if (ms.getStock() <= 0) {
            return 5;
        }
        if (!user.getEmail().toLowerCase().endsWith(".edu.sa")) {
            return 6;
        }
        double price = product.getPrice() * 0.90;
        if (user.getBalance() < price) {
            return 7;
        }
        ms.setStock(ms.getStock() - 1);
        user.setBalance(user.getBalance() - price);
        return 0;
    }

    public int promoteUser(String adminId, String userId) {
        User admin = getUserById(adminId);
        if (admin == null) {
            return 1;
        }
        if (!admin.getRole().equals("Admin")) {
            return 2;
        }
        User user = getUserById(userId);
        if (user == null) {
            return 3;
        }
        if (user.getRole().equals("Admin")) {
            return 4;
        }
        user.setRole("Admin");
        return 0;
    }
}
