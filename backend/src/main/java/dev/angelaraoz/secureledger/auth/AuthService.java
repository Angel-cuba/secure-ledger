package dev.angelaraoz.secureledger.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.angelaraoz.secureledger.auth.dto.LoginRequest;
import dev.angelaraoz.secureledger.auth.dto.AuthResponse;
import dev.angelaraoz.secureledger.auth.dto.RegisterRequest;
import dev.angelaraoz.secureledger.security.JwtService;
import dev.angelaraoz.secureledger.user.User;
import dev.angelaraoz.secureledger.user.UserRepository;

@Service 
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService   
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }
    
    @Transactional 
    public AuthResponse register(RegisterRequest request) {
        
        // Validate username and password
        // Check if username already exists
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
        
        // Check if password is at least 6 characters long
        if(request.password().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long");
        }
        
        // Encode the password
        String passwordHash = passwordEncoder.encode(request.password());
        
        // Create a new user and save it to the database
        User user = new User(
            request.username(),
            passwordHash
        );
        
        User savedUser = userRepository.save(user);
        
        return generateAuthResponse(savedUser.getId(), savedUser.getUsername());
        
    }  
    
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        
        // Validate username and password
        if(request.password().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long");
        }
        
        // Check if the username exists in the database
        User user = userRepository.findByUsername(request.username())
            .orElseThrow(() -> new IllegalArgumentException("Invalid username or it does not exist"));
        
        
        // Check if the password matches the stored password hash  
        if(!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid password");
        }
        
        return generateAuthResponse(user.getId(), user.getUsername());
    } 
    
    private AuthResponse generateAuthResponse(Long userId, String username) {
        // Generate a JWT token for the user

        return new AuthResponse(
            jwtService.generateToken(userId, username),
            "Bearer"
        );
    }
}