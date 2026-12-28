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

    // ===== Endpoint 12 =====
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

    // ===== Extra 1 =====
    @GetMapping("/affordable/{userId}")
    public ResponseEntity<?> getAffordableProducts(@PathVariable String userId) {
        ArrayList<Product> result = userService.getAffordableProducts(userId);
        if (result == null) {
            return ResponseEntity.status(400).body(new ApiResponse("user not found"));
        }
        return ResponseEntity.status(200).body(result);
    }

    // ===== Extra 2 =====
    @PutMapping("/gift-balance/{fromUserId}/{toUserId}/{amount}")
    public ResponseEntity<?> giftBalance(@PathVariable String fromUserId, @PathVariable String toUserId, @PathVariable Double amount) {
        if (amount <= 0) {
            return ResponseEntity.status(400).body(new ApiResponse("amount must be more than 0"));
        }
        int result = userService.giftBalance(fromUserId, toUserId, amount);
        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("sender not found"));
        }
        if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("receiver not found"));
        }
        if (result == 3) {
            return ResponseEntity.status(400).body(new ApiResponse("can not send balance to yourself"));
        }
        if (result == 4) {
            return ResponseEntity.status(400).body(new ApiResponse("not enough balance"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("balance sent"));
    }

    // ===== Extra 3 =====
    @PutMapping("/promote/{adminId}/{userId}")
    public ResponseEntity<?> promoteUser(@PathVariable String adminId, @PathVariable String userId) {
        int result = userService.promoteUser(adminId, userId);
        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("admin not found"));
        }
        if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("only admin can promote users"));
        }
        if (result == 3) {
            return ResponseEntity.status(400).body(new ApiResponse("user not found"));
        }
        if (result == 4) {
            return ResponseEntity.status(400).body(new ApiResponse("user is already admin"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("user promoted to admin"));
    }

    // ===== Extra 4 =====
    @PutMapping("/smart-pricing/{adminId}/{productId}")
    public ResponseEntity<?> smartPricing(@PathVariable String adminId, @PathVariable String productId) {
        int result = userService.smartPricing(adminId, productId);
        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("admin not found"));
        }
        if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("only admin can change prices"));
        }
        if (result == 3) {
            return ResponseEntity.status(400).body(new ApiResponse("product not found"));
        }
        if (result == 4) {
            return ResponseEntity.status(400).body(new ApiResponse("no merchant sells this product"));
        }
        if (result == 5) {
            return ResponseEntity.status(200).body(new ApiResponse("low stock: price increased by 10%"));
        }
        if (result == 6) {
            return ResponseEntity.status(200).body(new ApiResponse("high stock: price decreased by 10%"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("normal stock: price did not change"));
    }

    // ===== Bonus 1 =====
    @PutMapping("/buy-quantity/{userId}/{productId}/{merchantId}/{quantity}")
    public ResponseEntity<?> buyQuantity(@PathVariable String userId, @PathVariable String productId,
                                         @PathVariable String merchantId, @PathVariable Integer quantity) {
        if (quantity <= 0) {
            return ResponseEntity.status(400).body(new ApiResponse("quantity must be more than 0"));
        }
        int result = userService.buyQuantity(userId, productId, merchantId, quantity);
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
            return ResponseEntity.status(400).body(new ApiResponse("not enough stock"));
        }
        if (result == 6) {
            return ResponseEntity.status(400).body(new ApiResponse("not enough balance"));
        }
        if (result == 7) {
            return ResponseEntity.status(200).body(new ApiResponse("bought with 10% quantity discount"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("bought successfully"));
    }

    // ===== Bonus 3 =====
    @PutMapping("/student-buy/{userId}/{productId}/{merchantId}")
    public ResponseEntity<?> studentBuy(@PathVariable String userId, @PathVariable String productId, @PathVariable String merchantId) {
        int result = userService.studentBuy(userId, productId, merchantId);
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
            return ResponseEntity.status(400).body(new ApiResponse("student discount is only for emails that end with .edu.sa"));
        }
        if (result == 7) {
            return ResponseEntity.status(400).body(new ApiResponse("not enough balance"));
        }
        return ResponseEntity.status(200).body(new ApiResponse("bought with 10% student discount"));
    }
}
