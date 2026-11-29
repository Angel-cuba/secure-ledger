package dev.angelaraoz.secureledger.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import dev.angelaraoz.secureledger.auth.dto.LoginRequest;
import dev.angelaraoz.secureledger.auth.dto.AuthResponse;
import dev.angelaraoz.secureledger.auth.dto.RegisterRequest;
import jakarta.validation.Valid;

@Controller 
@RequestMapping ("/api/v1/auth")
public class AuthController {
    
    private final AuthService authService;
    
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        // Return a response with the created user details and HTTP status 201 (Created)
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }
    @PostMapping ("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
        
}
