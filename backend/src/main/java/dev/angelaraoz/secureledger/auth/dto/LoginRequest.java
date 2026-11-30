package dev.angelaraoz.secureledger.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(

    @Schema(
        description = "Registered username",
        example = "ledgeruser"
    )
    @NotBlank(message = "Username is required")
    @Size(
        max = 100,
        message = "Username must not exceed 100 characters"
    )
    String username,

    @Schema(
        description = "User password",
        format = "password"
    )
    @NotBlank(message = "Password is required")
    @Size(
        max = 32,
        message = "Password must not exceed 32 characters"
    )
    String password

) {
}