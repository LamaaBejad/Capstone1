package org.example.ecommerce.Service;

import lombok.RequiredArgsConstructor;
import org.example.ecommerce.Model.MerchantStock;
import org.example.ecommerce.Model.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class MerchantStockService {

    private final ProductService productService;
    private final MerchantService merchantService;

    private final ArrayList<MerchantStock> merchantStocks = new ArrayList<>();

    public ArrayList<MerchantStock> getMerchantStocks() {
        return merchantStocks;
    }

    // 0 -> added | 1 -> product not found | 2 -> merchant not found | 3 -> id already exists
    public int addMerchantStock(MerchantStock merchantStock) {
        if (productService.getProductById(merchantStock.getProductId()) == null) {
            return 1;
        }
        if (merchantService.getMerchantById(merchantStock.getMerchantId()) == null) {
            return 2;
        }
        for (MerchantStock ms : merchantStocks) {
            if (ms.getId().equalsIgnoreCase(merchantStock.getId())) {
                return 3;
            }
        }
        merchantStocks.add(merchantStock);
        return 0;
    }

    // 0 -> updated | 1 -> stock not found | 2 -> product not found | 3 -> merchant not found
    public int updateMerchantStock(String id, MerchantStock merchantStock) {
        if (productService.getProductById(merchantStock.getProductId()) == null) {
            return 2;
        }
        if (merchantService.getMerchantById(merchantStock.getMerchantId()) == null) {
            return 3;
        }
        for (int i = 0; i < merchantStocks.size(); i++) {
            if (merchantStocks.get(i).getId().equalsIgnoreCase(id)) {
                merchantStocks.set(i, merchantStock);
                return 0;
            }
        }
        return 1;
    }

    public boolean deleteMerchantStock(String id) {
        for (int i = 0; i < merchantStocks.size(); i++) {
            if (merchantStocks.get(i).getId().equalsIgnoreCase(id)) {
                merchantStocks.remove(i);
                return true;
            }
        }
        return false;
    }

    // used by addStock and by UserService (buy) | null -> this merchant does not sell this product
    public MerchantStock getStock(String productId, String merchantId) {
        for (MerchantStock ms : merchantStocks) {
            if (ms.getProductId().equalsIgnoreCase(productId)
                    && ms.getMerchantId().equalsIgnoreCase(merchantId)) {
                return ms;
            }
        }
        return null;
    }

    // ===== Endpoint 11: add more stock of a product to a merchant =====
    // 0 -> added | 1 -> product not found | 2 -> merchant not found | 3 -> merchant does not sell this product
    public int addStock(String productId, String merchantId, Integer amount) {
        if (productService.getProductById(productId) == null) {
            return 1;
        }
        if (merchantService.getMerchantById(merchantId) == null) {
            return 2;
        }
        MerchantStock ms = getStock(productId, merchantId);
        if (ms == null) {
            return 3;
        }
        ms.setStock(ms.getStock() + amount);
        return 0;
    }

    // ===== Bonus 2: products that no merchant has in stock (total stock is 0) =====
    public ArrayList<Product> getOutOfStockProducts() {
        ArrayList<Product> result = new ArrayList<>();
        for (Product product : productService.getProducts()) {
            int totalStock = 0;
            for (MerchantStock ms : merchantStocks) {
                if (ms.getProductId().equalsIgnoreCase(product.getId())) {
                    totalStock += ms.getStock();
                }
            }
            if (totalStock == 0) {
                result.add(product);
            }
        }
        return result;
    }
}
