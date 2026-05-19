package com.aulaglobal.gateway.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Convierte el token JWT de Keycloak al formato que Spring Security entiende.
 *
 * Keycloak incluye los roles del usuario dentro del token JWT en una
 * estructura anidada llamada "realm_access.roles". Este converter
 * extrae esos roles y los convierte en GrantedAuthority de Spring.
 *
 * Ejemplo de token JWT de Keycloak (decodificado):
 * {
 *   "sub": "uuid-del-usuario",
 *   "preferred_username": "estudiante1",
 *   "email": "estudiante1@aulaglobal.com",
 *   "realm_access": {
 *     "roles": ["estudiante", "offline_access"]
 *   }
 * }
 */
public class KeycloakJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> authorities = extractRoles(jwt);
        return new JwtAuthenticationToken(jwt, authorities, getPrincipalName(jwt));
    }

    /**
     * Extrae los roles del campo realm_access.roles del token Keycloak
     */
    @SuppressWarnings("unchecked")
    private Collection<GrantedAuthority> extractRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");

        if (realmAccess == null || !realmAccess.containsKey("roles")) {
            return Collections.emptyList();
        }

        List<String> roles = (List<String>) realmAccess.get("roles");

        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .collect(Collectors.toList());
    }

    /**
     * Usa preferred_username como nombre del usuario autenticado
     */
    private String getPrincipalName(Jwt jwt) {
        String username = jwt.getClaimAsString("preferred_username");
        return username != null ? username : jwt.getSubject();
    }
}
