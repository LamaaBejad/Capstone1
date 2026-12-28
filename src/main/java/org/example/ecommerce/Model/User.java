package org.example.ecommerce.Model;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {

    @NotEmpty(message = "id must not be empty")
    private String id;

    @NotEmpty(message = "username must not be empty")
    @Size(min = 6, message = "username must be more than 5 characters")
    private String username;

    @NotEmpty(message = "password must not be empty")
    @Size(min = 7, message = "password must be more than 6 characters")
    @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d).+$", message = "password must contain letters and digits")
    private String password;

    @NotEmpty(message = "email must not be empty")
    @Email(message = "email must be valid")
    private String email;

    @NotEmpty(message = "role must not be empty")
    @Pattern(regexp = "^(Admin|Customer)$", message = "role must be Admin or Customer")
    private String role;

    @NotNull(message = "balance must not be empty")
    @Positive(message = "balance must be positive")
    private Double balance;

}
