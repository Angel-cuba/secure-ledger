package dev.angelaraoz.secureledger.transaction.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

public record TransactionResponse(
        Long id,
        BigDecimal amount,
        String currency,
        String description,
        String counterpartyIban,
        Instant createdAt
        ) {

    @JsonProperty("amountExact")
    @Schema(description = "Exact decimal amount without exponent notation", example = "150.5")
    public String getAmountExact() {
        return amount.stripTrailingZeros().toPlainString();
    }
}
