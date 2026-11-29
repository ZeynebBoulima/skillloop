package com.skillloop.catalog.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class JwtRolesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private final String claimPath;

    public JwtRolesConverter(String claimPath) {
        this.claimPath = claimPath;
    }

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Object value = resolve(jwt);
        List<String> raw;
        if (value instanceof Collection<?> values) {
            raw = values.stream().map(String::valueOf).toList();
        } else if (value instanceof String text) {
            raw = Arrays.asList(text.split("[,\\s]+"));
        } else {
            raw = List.of();
        }
        Set<GrantedAuthority> authorities = new LinkedHashSet<>();
        for (String role : raw) {
            if (role == null || role.isBlank()) {
                continue;
            }
            String name = role.trim().toUpperCase();
            authorities.add(new SimpleGrantedAuthority(name.startsWith("ROLE_") ? name : "ROLE_" + name));
        }
        return authorities;
    }

    private Object resolve(Jwt jwt) {
        String[] parts = claimPath.split("\\.");
        Object current = jwt.getClaim(parts[0]);
        for (int i = 1; i < parts.length && current != null; i++) {
            current = current instanceof Map<?, ?> map ? map.get(parts[i]) : null;
        }
        return current;
    }
}
