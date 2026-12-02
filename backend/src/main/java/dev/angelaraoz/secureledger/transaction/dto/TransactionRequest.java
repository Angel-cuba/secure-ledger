package dev.angelaraoz.secureledger.transaction.dto;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Locale;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import org.apache.commons.validator.routines.IBANValidator;

import io.swagger.v3.oas.annotations.media.Schema;

public record TransactionRequest(

    @Schema(
        description = """
            Positive transaction amount with up to 15 integer
            digits and 4 decimal places.
            """,
        example = "150.5000",
        minimum = "0",
        exclusiveMinimum = true,
        maximum = "1000000000000000",
        exclusiveMaximum = true,
        multipleOf = 0.0001
    )
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    @Digits(
        integer = 15,
        fraction = 4,
        message = "Amount must have up to 15 digits and 4 decimal places"
    )
    BigDecimal amount,

    @Schema(
        description = """
            Supported ISO 4217 currency code.
            Normalized to uppercase.
            """,
        example = "EUR"
    )
    @NotBlank(message = "Currency is required")
    String currency,

    @Schema(
        description = "Transaction description",
        example = "Invoice payment",
        minLength = 1,
        maxLength = 500
    )
    @NotBlank(message = "Description is required")
    @Pattern(regexp = "[^\\x00]*", message = "Description must not contain a null character")
    @Size(
        max = 500,
        message = "Description must not exceed 500 characters"
    )
    String description,

    @Schema(
        description = """
            Valid counterparty IBAN, including country-specific
            format and checksum validation.
            Spaces are removed and letters normalized to uppercase.
            """,
        example = "DE89370400440532013000"
    )
    @NotBlank(message = "Counterparty IBAN is required")
    String counterpartyIban

) {

    public TransactionRequest {

        if (currency != null) {
            currency = currency
                .strip()
                .toUpperCase(Locale.ROOT);
        }

        if (counterpartyIban != null) {
            counterpartyIban = counterpartyIban
                .replaceAll("\\s+", "")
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

        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    @JsonIgnore
    @AssertTrue(message = "Counterparty IBAN is invalid")
    public boolean isCounterpartyIbanValid() {

        return counterpartyIban == null
            || counterpartyIban.isBlank()
            || IBANValidator.getInstance().isValid(counterpartyIban);
    }
}