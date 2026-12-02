package com.skillloop.catalog.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtRolesConverterTest {

    private static Jwt jwt(Map<String, Object> claims) {
        return Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .subject("u-1")
                .claims(c -> c.putAll(claims))
                .build();
    }

    private static Set<String> names(Collection<GrantedAuthority> authorities) {
        return authorities.stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
    }

    @Test
    void readsListClaim() {
        var result = new JwtRolesConverter("roles").convert(jwt(Map.of("roles", List.of("student", "ADMIN"))));
        assertEquals(Set.of("ROLE_STUDENT", "ROLE_ADMIN"), names(result));
    }

    @Test
    void readsStringClaimSeparatedBySpacesOrCommas() {
        var result = new JwtRolesConverter("roles").convert(jwt(Map.of("roles", "STUDENT, MENTOR ADMIN")));
        assertEquals(Set.of("ROLE_STUDENT", "ROLE_MENTOR", "ROLE_ADMIN"), names(result));
    }

    @Test
    void keepsExistingRolePrefixOnlyOnce() {
        var result = new JwtRolesConverter("roles").convert(jwt(Map.of("roles", List.of("ROLE_STUDENT"))));
        assertEquals(Set.of("ROLE_STUDENT"), names(result));
    }

    @Test
    void readsNestedClaimPath() {
        var token = jwt(Map.of("realm_access", Map.of("roles", List.of("MODERATOR"))));
        var result = new JwtRolesConverter("realm_access.roles").convert(token);
        assertEquals(Set.of("ROLE_MODERATOR"), names(result));
    }

    @Test
    void missingClaimGivesNoAuthorities() {
        var result = new JwtRolesConverter("roles").convert(jwt(Map.of("scope", "read")));
        assertTrue(result.isEmpty());
    }
}
