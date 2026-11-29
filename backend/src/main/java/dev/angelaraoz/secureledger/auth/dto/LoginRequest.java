package dev.angelaraoz.secureledger.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
    @NotBlank (message = "Username is required")
    @Size (min = 3, max = 20)
    String username,
    
    @NotBlank (message = "Password is required")
    @Size (min = 8, max = 32)
    String password
) {
    
}
