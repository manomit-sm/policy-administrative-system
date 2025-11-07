package com.ipas.backend.util;

import com.ipas.backend.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public record CurrentUserProvider() {

    public String getUserId() {
        Jwt jwt = getJwt();
        return jwt != null ? jwt.getClaim("sub") : null;
    }

    public String getUserName() {
        Jwt jwt = getJwt();
        return jwt != null ? jwt.getClaim("username") : null;
    }

    private Jwt getJwt() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            return jwt;
        }
        throw new UnauthorizedException("Invalid access token");
    }
}
