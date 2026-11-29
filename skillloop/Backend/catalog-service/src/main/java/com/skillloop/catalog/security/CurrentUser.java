package com.skillloop.catalog.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Set;
import java.util.stream.Collectors;

public record CurrentUser(String id, Set<String> roles) {

    public static CurrentUser from(JwtAuthenticationToken token) {
        Set<String> roles = token.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .collect(Collectors.toSet());
        return new CurrentUser(token.getToken().getSubject(), roles);
    }

    public boolean isAdmin() {
        return roles.contains("ADMIN");
    }

    public boolean isStaff() {
        return roles.contains("ADMIN") || roles.contains("MODERATOR");
    }
}
