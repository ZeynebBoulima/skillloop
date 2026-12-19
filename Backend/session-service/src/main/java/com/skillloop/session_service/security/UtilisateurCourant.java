package com.skillloop.session_service.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public final class UtilisateurCourant {

    private UtilisateurCourant() {}

    private static JwtAuthenticationToken authentification() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a instanceof JwtAuthenticationToken jwt) {
            return jwt;
        }
        throw new IllegalStateException("Aucun utilisateur authentifié");
    }

    // L'identifiant est le champ "sub" du jeton
    public static String id() {
        return authentification().getName();
    }

    public static boolean estAdminOuModerateur() {
        return authentification().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")
                        || a.getAuthority().equals("ROLE_MODERATOR"));
    }

    // Pour transmettre le jeton aux autres services
    public static String autorisation() {
        return "Bearer " + authentification().getToken().getTokenValue();
    }
}