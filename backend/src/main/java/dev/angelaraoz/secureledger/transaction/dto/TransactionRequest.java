package dev.angelaraoz.secureledger.transaction.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TransactionRequest(
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    @Digits (integer = 15, fraction = 4, message = "Amount must have up to 15 digits and 4 decimal places")
    BigDecimal amount,
    
    @NotBlank (message = "Currency is required")
    @Pattern (regexp = "^[A-Z]{3}$", message = "Currency must be a three-letter uppercase code")
    String currency,
    
    @NotBlank (message = "Description is required")
    @Size (max = 500, message = "Description must not exceed 500 characters")
    String description,
    
    @NotBlank (message = "Counterparty IBAN is required")
    @Pattern (regexp = "^[A-Z]{2}[0-9]{2}[A-Z0-9]{11,30}$", message = "Counterparty IBAN must be a valid IBAN format")
    String counterpartyIban 
) {
    
}
