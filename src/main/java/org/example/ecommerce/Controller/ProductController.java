package org.example.ecommerce.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.ecommerce.ApiResponse.ApiResponse;
import org.example.ecommerce.Model.Product;
import org.example.ecommerce.Service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/v1/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/get")
    public ResponseEntity<?> getProducts() {
        return ResponseEntity.status(200).body(productService.getProducts());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addProduct(@RequestBody @Valid Product product, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(new ApiResponse(errors.getFieldError().getDefaultMessage()));
        }
        int result = productService.addProduct(product);
        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("category not found"));
        }
        if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("product id already exists"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("product added"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable String id, @RequestBody @Valid Product product, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(new ApiResponse(errors.getFieldError().getDefaultMessage()));
        }
        int result = productService.updateProduct(id, product);
        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("product not found"));
        }
        if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("category not found"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("product updated"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable String id) {
        boolean isDeleted = productService.deleteProduct(id);
        if (isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("product deleted"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("product not found"));
    }

    // ===== Extra 5 =====
    @GetMapping("/cheaper/{productId}")
    public ResponseEntity<?> getCheaperAlternatives(@PathVariable String productId) {
        ArrayList<Product> result = productService.getCheaperAlternatives(productId);
        if (result == null) {
            return ResponseEntity.status(400).body(new ApiResponse("product not found"));
        }
        return ResponseEntity.status(200).body(result);
    }
}
