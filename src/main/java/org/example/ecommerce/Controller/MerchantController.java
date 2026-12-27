package org.example.ecommerce.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.ecommerce.ApiResponse.ApiResponse;
import org.example.ecommerce.Model.Merchant;
import org.example.ecommerce.Service.MerchantService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/merchant")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantservice;

    @GetMapping("/get")
    public ResponseEntity<?> getMerchants(){
        return ResponseEntity.status(200).body(merchantservice.getMerchants());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addMerchant (@RequestBody @Valid Merchant merchant, Errors errors){
        if(errors.hasErrors()){
            return ResponseEntity.status(400).body(new ApiResponse(errors.getFieldError().getDefaultMessage()));
        }
        merchantservice.addMerchant(merchant);
        return ResponseEntity.status(200).body(new ApiResponse("merchant added"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updeteMerchant (@PathVariable String id, @RequestBody @Valid Merchant merchant,Errors errors) {
        if(errors.hasErrors()){
            return ResponseEntity.status(400).body(new ApiResponse(errors.getFieldError().getDefaultMessage()));
        }
        boolean isUpdated = merchantservice.updateMerchant(id,merchant);
        if (isUpdated) {
            return ResponseEntity.status(200).body(new ApiResponse("merchant updated"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("merchant not found"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteMerchant (@PathVariable String id) {
        boolean isDeleted = merchantservice.deleteMerchant(id);
        if(isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("merchant deleted"));
        }
        return ResponseEntity.status(400).body(new ApiResponse("merchant not found"));
    }

}
