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

    public MerchantStock getStock(String productId, String merchantId) {
        for (MerchantStock ms : merchantStocks) {
            if (ms.getProductId().equalsIgnoreCase(productId)
                    && ms.getMerchantId().equalsIgnoreCase(merchantId)) {
                return ms;
            }
        }
        return null;
    }

    public int addStock(String productId, String merchantId, Integer amount) {
        if (amount <= 0) {
            return 1;
        }
        if (productService.getProductById(productId) == null) {
            return 2;
        }
        if (merchantService.getMerchantById(merchantId) == null) {
            return 3;
        }
        MerchantStock ms = getStock(productId, merchantId);
        if (ms == null) {
            return 4;
        }
        ms.setStock(ms.getStock() + amount);
        return 0;
    }

    public int smartPricing(String merchantId, String productId) {
        if (merchantService.getMerchantById(merchantId) == null) {
            return 1;
        }
        Product product = productService.getProductById(productId);
        if (product == null) {
            return 2;
        }
        MerchantStock ms = getStock(productId, merchantId);
        if (ms == null) {
            return 3;
        }
        int totalStock = 0;
        for (MerchantStock stock : merchantStocks) {
            if (stock.getProductId().equalsIgnoreCase(productId)) {
                totalStock += stock.getStock();
            }
        }
        if (totalStock < 10) {
            product.setPrice(product.getPrice() * 1.10);
            return 4;
        }
        if (totalStock > 50) {
            product.setPrice(product.getPrice() * 0.90);
            return 5;
        }
        return 6;
    }
}