package dev.angelaraoz.secureledger.transaction.dto;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Locale;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.angelaraoz.secureledger.exception.BadRequestException;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import org.apache.commons.validator.routines.IBANValidator;

public record TransactionRequest(
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    @Digits (integer = 15, fraction = 4, message = "Amount must have up to 15 digits and 4 decimal places")
    BigDecimal amount,
    
    @NotBlank (message = "Currency is required")
    String currency,
    
    @NotBlank (message = "Description is required")
    @Size (max = 500, message = "Description must not exceed 500 characters")
    String description,
    
    @NotBlank (message = "Counterparty IBAN is required")
    String counterpartyIban 
) {
   public TransactionRequest {
    if (currency != null) {
        currency = currency.strip().toUpperCase(Locale.ROOT);
    }
    if (counterpartyIban != null) {
        counterpartyIban = counterpartyIban.replaceAll("\\s+", "")
            .toUpperCase(Locale.ROOT);
    }
}

        @JsonIgnore
        @AssertTrue(message = "Currency must be a supported ISO 4217 code")
        public boolean isCurrencyValid() {
            if (currency == null || currency.isBlank()) {
                return true;
            }

            try {
                Currency.getInstance(currency);
                return true;
            } catch (BadRequestException exception) {
                return false;
            }
        }

        @JsonIgnore
        @AssertTrue(message = "Counterparty IBAN is invalid")
        public boolean isCounterpartyIbanValid() {
            return counterpartyIban == null || counterpartyIban.isBlank()
                || IBANValidator.getInstance().isValid(counterpartyIban);
        } 
}
