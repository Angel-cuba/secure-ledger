package dev.angelaraoz.secureledger.security;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service 
public class JwtService {
    
    private final JwtEncoder jwtEncoder;
    private final long expiration;
    
    public JwtService(JwtEncoder jwtEncoder, @Value("${app.jwt.expiration}") long expiration) {
        this.jwtEncoder = jwtEncoder;
        this.expiration = expiration;
    }
    
    public String generateToken(Long userId, String username){
        Instant now = Instant.now();
        
        // Create JWT claims
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("secure-ledger")
            .subject(userId.toString())
            .claim("username", username)
            .issuedAt(now)
            .expiresAt(now.plusSeconds(expiration))
            .build();
            
        // Create JWT header
        JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();
        
        // Encode the JWT and return the token value
        return jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();
    }
}
