package org.example.ecommerce.Model;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Product {
    @NotEmpty(message = "id must not be empty")
    private String id;

    @NotEmpty(message = "name must not be empty")
    @Size(min = 4 , message = "name must be more than 3 characters")
    private String name;

    @NotNull(message = "price must not be null")
    @PositiveOrZero(message = "price must be positive")
    private Double price;

    @NotEmpty(message = "categoryId must not be empty")
    private String categoryId;
}
