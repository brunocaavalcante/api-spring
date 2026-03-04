package com.api.apispring.shared.infrastructure.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * ============================================================
 * JWT AUTHENTICATION CONVERTER — Extrator de Roles do Keycloak
 * ============================================================
 * O Spring Security espera roles em "scope"/"authorities".
 * O Keycloak coloca em "realm_access.roles" e "resource_access.<client>.roles".
 * Este converter faz a tradução entre os formatos.
 *
 * ESTRUTURA DO TOKEN KEYCLOAK:
 * {
 *   "realm_access": { "roles": ["ADMIN", "USER"] },
 *   "resource_access": { "api-client": { "roles": ["manage-users"] } }
 * }
 *
 * Resultado: roles com prefixo "ROLE_" → @PreAuthorize("hasRole('ADMIN')") funciona.
 * ============================================================
 */
@Component
@RequiredArgsConstructor
public class JwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final JwtGrantedAuthoritiesConverter defaultConverter = new JwtGrantedAuthoritiesConverter();

    @Value("${keycloak.client-id}")
    private String clientId;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> authorities = Stream.concat(
                defaultConverter.convert(jwt).stream(),
                extractKeycloakRoles(jwt).stream()
        ).collect(Collectors.toSet());

        return new JwtAuthenticationToken(jwt, authorities, extractPrincipalName(jwt));
    }

    @SuppressWarnings("unchecked")
    private Collection<GrantedAuthority> extractKeycloakRoles(Jwt jwt) {
        Set<String> roles = new HashSet<>();

        // 1. Roles do Realm (valem para todos os clients)
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess != null) {
            List<String> realmRoles = (List<String>) realmAccess.get("roles");
            if (realmRoles != null) roles.addAll(realmRoles);
        }

        // 2. Roles do Resource (específicas para este client)
        Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
        if (resourceAccess != null && resourceAccess.containsKey(clientId)) {
            Map<String, Object> clientAccess = (Map<String, Object>) resourceAccess.get(clientId);
            List<String> clientRoles = (List<String>) clientAccess.get("roles");
            if (clientRoles != null) roles.addAll(clientRoles);
        }

        // "ADMIN" → "ROLE_ADMIN" (exigido pelo Spring Security para hasRole())
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .collect(Collectors.toSet());
    }

    private String extractPrincipalName(Jwt jwt) {
        String preferredUsername = jwt.getClaimAsString("preferred_username");
        return preferredUsername != null ? preferredUsername : jwt.getSubject();
    }
}
