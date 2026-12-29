package org.example.ecommerce.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.ecommerce.ApiResponse.ApiResponse;
import org.example.ecommerce.Model.Product;
import org.example.ecommerce.Model.User;
import org.example.ecommerce.Service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/get")
    public ResponseEntity<?> getUsers() {
        return ResponseEntity.status(200).body(userService.getUsers());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addUser(@RequestBody @Valid User user, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(new ApiResponse(errors.getFieldError().getDefaultMessage()));
        }
        boolean isAdded = userService.addUser(user);
        if (!isAdded) {
            return ResponseEntity.status(400).body(new ApiResponse("user id already exists"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("user added"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateUser(@PathVariable String id, @RequestBody @Valid User user, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(new ApiResponse(errors.getFieldError().getDefaultMessage()));
        }
        boolean isUpdated = userService.updateUser(id, user);
        if (isUpdated) {
            return ResponseEntity.status(200).body(new ApiResponse("user updated"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("user not found"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable String id) {
        boolean isDeleted = userService.deleteUser(id);
        if (isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("user deleted"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("user not found"));
    }

    @PutMapping("/buy/{userId}/{productId}/{merchantId}")
    public ResponseEntity<?> buyProduct(@PathVariable String userId, @PathVariable String productId, @PathVariable String merchantId) {
        int result = userService.buyProduct(userId, productId, merchantId);
        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("user not found"));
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
        if (result == 5) {
            return ResponseEntity.status(400).body(new ApiResponse("product is out of stock"));
        }
        if (result == 6) {
            return ResponseEntity.status(400).body(new ApiResponse("not enough balance"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("product bought successfully"));
    }

    @GetMapping("/affordable/{userId}")
    public ResponseEntity<?> getAffordableProducts(@PathVariable String userId) {
        ArrayList<Product> result = userService.getAffordableProducts(userId);
        if (result == null) {
            return ResponseEntity.status(400).body(new ApiResponse("user not found"));
        }
        return ResponseEntity.status(200).body(result);
    }

    @PutMapping("/buy-quantity/{userId}/{productId}/{merchantId}/{quantity}")
    public ResponseEntity<?> buyQuantity(@PathVariable String userId, @PathVariable String productId,
                                         @PathVariable String merchantId, @PathVariable Integer quantity) {
        int result = userService.buyQuantity(userId, productId, merchantId, quantity);
        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("quantity must be more than 0"));
        }
        if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("user not found"));
        }
        if (result == 3) {
            return ResponseEntity.status(400).body(new ApiResponse("product not found"));
        }
        if (result == 4) {
            return ResponseEntity.status(400).body(new ApiResponse("merchant not found"));
        }
        if (result == 5) {
            return ResponseEntity.status(400).body(new ApiResponse("this merchant does not sell this product"));
        }
        if (result == 6) {
            return ResponseEntity.status(400).body(new ApiResponse("not enough stock"));
        }
        if (result == 7) {
            return ResponseEntity.status(400).body(new ApiResponse("not enough balance"));
        }
        if (result == 8) {
            return ResponseEntity.status(200).body(new ApiResponse("bought with 10% quantity discount"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("bought successfully"));
    }

    @GetMapping("/target-customers/{merchantId}/{productId}")
    public ResponseEntity<?> getTargetCustomers(@PathVariable String merchantId, @PathVariable String productId) {
        int result = userService.checkTargetCustomers(merchantId, productId);
        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("merchant not found"));
        }
        if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("product not found"));
        }
        if (result == 3) {
            return ResponseEntity.status(400).body(new ApiResponse("this merchant does not sell this product"));
        }
        return ResponseEntity.status(200).body(userService.getTargetCustomers(productId));
    }

    @GetMapping("/best-selling/{adminId}")
    public ResponseEntity<?> getBestSellingProduct(@PathVariable String adminId) {
        int result = userService.checkBestSelling(adminId);
        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("admin not found"));
        }
        if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("only admin can see this report"));
        }
        if (result == 3) {
            return ResponseEntity.status(400).body(new ApiResponse("no product has been sold yet"));
        }
        return ResponseEntity.status(200).body(new ApiResponse(userService.getBestSellingReport()));
    }
}