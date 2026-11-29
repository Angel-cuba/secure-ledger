package dev.angelaraoz.secureledger.auth.dto;

public record AuthResponse(
    String accessToken,
    String tokenType
) {
    
}
