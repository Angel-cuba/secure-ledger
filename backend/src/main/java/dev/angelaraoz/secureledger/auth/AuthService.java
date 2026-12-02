package dev.angelaraoz.secureledger.auth;

import java.nio.charset.StandardCharsets;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.angelaraoz.secureledger.auth.dto.LoginRequest;
import dev.angelaraoz.secureledger.auth.dto.AuthResponse;
import dev.angelaraoz.secureledger.auth.dto.RegisterRequest;
import dev.angelaraoz.secureledger.exception.BadRequestException;
import dev.angelaraoz.secureledger.exception.DuplicateUsernameException;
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
            throw new DuplicateUsernameException();
        }
        
        // Checking password
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadRequestException("Password must not exceed 72 bytes");
            }
        
        // Encode the password
        String passwordHash = passwordEncoder.encode(request.password());
        
        // Create a new user and save it to the database
        User user = new User(
            request.username(),
            passwordHash
        );
        
        User savedUser;
        try {
            savedUser = userRepository.save(user);
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof ConstraintViolationException violation
                && "uq_users_username".equals(violation.getConstraintName())) {
                throw new DuplicateUsernameException();
            }
            throw exception;
        }
        
        return generateAuthResponse(savedUser.getId(), savedUser.getUsername());
        
    }  
    
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

    // Validate username and password
    // Reject passwords exceeding BCrypt's 72-byte limit.
    if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
        throw new BadCredentialsException("Invalid username or password");
    }

        // Check if the username exists in the database
        // Return a generic authentication error to avoid revealing account existence.
        User user = userRepository.findByUsername(request.username())
                    .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        // Check if the password matches the stored password hash
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid username or password");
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