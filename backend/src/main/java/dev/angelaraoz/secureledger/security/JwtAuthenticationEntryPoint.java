package dev.angelaraoz.secureledger.security;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@Component 
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint{
    
    private final SecurityHandler securityHandler;
    
    private final BearerTokenAuthenticationEntryPoint delegate = new BearerTokenAuthenticationEntryPoint();
    
    public JwtAuthenticationEntryPoint(SecurityHandler securityHandler){
        this.securityHandler = securityHandler;
    }
    
@Override
    public void commence(
        HttpServletRequest request,
        HttpServletResponse response,
        AuthenticationException exception
    ) throws IOException {
        delegate.commence(request, response, exception);
        HttpStatus status = HttpStatus.valueOf(response.getStatus());
        securityHandler.write(request,response,status,status == HttpStatus.BAD_REQUEST
                ? "Invalid authentication request"
                : "Authentication is required or the access token is invalid");
    }
    
}
