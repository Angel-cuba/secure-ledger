package dev.angelaraoz.secureledger.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.angelaraoz.secureledger.auth.dto.RegisterRequest;
import dev.angelaraoz.secureledger.auth.dto.RegisterResponse;
import dev.angelaraoz.secureledger.user.User;
import dev.angelaraoz.secureledger.user.UserRepository;

@Service 
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Transactional 
    public RegisterResponse register(RegisterRequest request) {
        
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
        
        return new RegisterResponse(savedUser.getId(), savedUser.getUsername());
        
    }   

}
