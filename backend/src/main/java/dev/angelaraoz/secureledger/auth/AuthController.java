package dev.angelaraoz.secureledger.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import dev.angelaraoz.secureledger.auth.dto.RegisterRequest;
import dev.angelaraoz.secureledger.auth.dto.RegisterResponse;
import jakarta.validation.Valid;

@Controller 
@RequestMapping ("/api/v1/auth")
public class AuthController {
    
    private final AuthService authService;
    
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        // Call the AuthService to handle the registration logic
        RegisterResponse response = authService.register(request);
        // Return a response with the created user details and HTTP status 201 (Created)
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
