package org.example.ecommerce.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.ecommerce.ApiResponse.ApiResponse;
import org.example.ecommerce.Model.MerchantStock;
import org.example.ecommerce.Service.MerchantStockService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/merchant-stock")
@RequiredArgsConstructor
public class MerchantStockController {

    private final MerchantStockService merchantStockService;

    @GetMapping("/get")
    public ResponseEntity<?> getMerchantStocks() {
        return ResponseEntity.status(200).body(merchantStockService.getMerchantStocks());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addMerchantStock(@RequestBody @Valid MerchantStock merchantStock, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(new ApiResponse(errors.getFieldError().getDefaultMessage()));
        }
        int result = merchantStockService.addMerchantStock(merchantStock);
        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("product not found"));
        }
        if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("merchant not found"));
        }
        if (result == 3) {
            return ResponseEntity.status(400).body(new ApiResponse("merchant stock id already exists"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("merchant stock added"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateMerchantStock(@PathVariable String id, @RequestBody @Valid MerchantStock merchantStock, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(new ApiResponse(errors.getFieldError().getDefaultMessage()));
        }
        int result = merchantStockService.updateMerchantStock(id, merchantStock);
        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("merchant stock not found"));
        }
        if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("product not found"));
        }
        if (result == 3) {
            return ResponseEntity.status(400).body(new ApiResponse("merchant not found"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("merchant stock updated"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteMerchantStock(@PathVariable String id) {
        boolean isDeleted = merchantStockService.deleteMerchantStock(id);
        if (isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("merchant stock deleted"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("merchant stock not found"));
    }

    @PutMapping("/add-stock/{productId}/{merchantId}/{amount}")
    public ResponseEntity<?> addStock(@PathVariable String productId, @PathVariable String merchantId, @PathVariable Integer amount) {
        int result = merchantStockService.addStock(productId, merchantId, amount);
        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("amount must be more than 0"));
        }
        if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("product not found"));
        }
        if (result == 3) {
            return ResponseEntity.status(400).body(new ApiResponse("merchant not found"));
        }
        if (result == 4) {
            return ResponseEntity.status(400).body(new ApiResponse("this merchant does not sell this product"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("stock added"));
    }

    @PutMapping("/smart-pricing/{merchantId}/{productId}")
    public ResponseEntity<?> smartPricing(@PathVariable String merchantId, @PathVariable String productId) {
        int result = merchantStockService.smartPricing(merchantId, productId);
        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("merchant not found"));
        }
        if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("product not found"));
        }
        if (result == 3) {
            return ResponseEntity.status(400).body(new ApiResponse("this merchant does not sell this product"));
        }
        if (result == 4) {
            return ResponseEntity.status(200).body(new ApiResponse("low stock: price increased by 10%"));
        }
        if (result == 5) {
            return ResponseEntity.status(200).body(new ApiResponse("high stock: price decreased by 10%"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("normal stock: price did not change"));
    }
}