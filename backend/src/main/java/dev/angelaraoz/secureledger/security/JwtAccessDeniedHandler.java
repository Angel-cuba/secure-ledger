package dev.angelaraoz.secureledger.security;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAccessDeniedHandler
    implements AccessDeniedHandler {

    private final SecurityHandler securityHandler;

    private final BearerTokenAccessDeniedHandler delegate =
        new BearerTokenAccessDeniedHandler();

    public JwtAccessDeniedHandler(
        SecurityHandler securityHandler
    ) {
        this.securityHandler = securityHandler;
    }

    @Override
    public void handle(
        HttpServletRequest request,
        HttpServletResponse response,
        AccessDeniedException exception
    ) throws IOException {

        delegate.handle(request, response, exception);

        securityHandler.write(
            request,
            response,
            HttpStatus.FORBIDDEN,
            "You do not have permission to access this resource"
        );
    }
}