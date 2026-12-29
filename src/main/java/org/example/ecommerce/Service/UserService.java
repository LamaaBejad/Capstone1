package org.example.ecommerce.Service;

import lombok.RequiredArgsConstructor;
import org.example.ecommerce.Model.MerchantStock;
import org.example.ecommerce.Model.Product;
import org.example.ecommerce.Model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;

@Service
@RequiredArgsConstructor
public class UserService {

    private final ProductService productService;
    private final MerchantService merchantService;
    private final MerchantStockService merchantStockService;

    private final ArrayList<User> users = new ArrayList<>();
    private final HashMap<String, Integer> soldCount = new HashMap<>();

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
        String key = ms.getMerchantId() + "-" + product.getId();
        soldCount.put(key, soldCount.getOrDefault(key, 0) + 1);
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

    public int buyQuantity(String userId, String productId, String merchantId, Integer quantity) {
        if (quantity <= 0) {
            return 1;
        }
        User user = getUserById(userId);
        if (user == null) {
            return 2;
        }
        Product product = productService.getProductById(productId);
        if (product == null) {
            return 3;
        }
        if (merchantService.getMerchantById(merchantId) == null) {
            return 4;
        }
        MerchantStock ms = merchantStockService.getStock(productId, merchantId);
        if (ms == null) {
            return 5;
        }
        if (ms.getStock() < quantity) {
            return 6;
        }
        double total = product.getPrice() * quantity;
        boolean hasDiscount = quantity >= 5;
        if (hasDiscount) {
            total = total * 0.90;
        }
        if (user.getBalance() < total) {
            return 7;
        }
        ms.setStock(ms.getStock() - quantity);
        user.setBalance(user.getBalance() - total);
        String key = ms.getMerchantId() + "-" + product.getId();
        soldCount.put(key, soldCount.getOrDefault(key, 0) + quantity);
        if (hasDiscount) {
            return 8;
        }
        return 0;
    }

    public int checkTargetCustomers(String merchantId, String productId) {
        if (merchantService.getMerchantById(merchantId) == null) {
            return 1;
        }
        if (productService.getProductById(productId) == null) {
            return 2;
        }
        if (merchantStockService.getStock(productId, merchantId) == null) {
            return 3;
        }
        return 0;
    }

    public ArrayList<User> getTargetCustomers(String productId) {
        Product product = productService.getProductById(productId);
        ArrayList<User> result = new ArrayList<>();
        for (User user : users) {
            if (user.getRole().equals("Customer") && user.getBalance() >= product.getPrice()) {
                result.add(user);
            }
        }
        return result;
    }

    public int getSoldCount(String merchantId, String productId) {
        return soldCount.getOrDefault(merchantId + "-" + productId, 0);
    }

    public int checkBestSelling(String merchantId) {
        if (merchantService.getMerchantById(merchantId) == null) {
            return 1;
        }
        if (getBestSellingStock(merchantId) == null) {
            return 2;
        }
        return 0;
    }

    public MerchantStock getBestSellingStock(String merchantId) {
        MerchantStock best = null;
        int max = 0;
        for (MerchantStock ms : merchantStockService.getMerchantStocks()) {
            if (ms.getMerchantId().equalsIgnoreCase(merchantId)) {
                int sold = getSoldCount(ms.getMerchantId(), ms.getProductId());
                if (sold > max) {
                    max = sold;
                    best = ms;
                }
            }
        }
        return best;
    }

    public String getBestSellingReport(String merchantId) {
        MerchantStock best = getBestSellingStock(merchantId);
        Product product = productService.getProductById(best.getProductId());
        return product.getName() + " is your best selling product: " + getSoldCount(best.getMerchantId(), best.getProductId()) + " pieces sold";
    }
}