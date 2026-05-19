package com.aulaglobal.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuración de seguridad del API Gateway con Keycloak SSO.
 *
 * Flujo de autenticación:
 *  1. Cliente obtiene un token JWT de Keycloak (POST /realms/aulaglobal/protocol/openid-connect/token)
 *  2. Cliente incluye el token en cada petición: Authorization: Bearer <token>
 *  3. Este filtro intercepta TODAS las peticiones
 *  4. Valida el token contra las claves públicas de Keycloak (jwk-set-uri)
 *  5. Si es válido → deja pasar al GatewayController
 *  6. Si no es válido o no hay token → responde 401 Unauthorized
 *
 * Rutas públicas (sin token):
 *  - /auth/**     → para que el cliente pueda obtener el token
 *  - /api/health  → health check sin autenticación
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Deshabilitar CSRF (no aplica en APIs REST stateless)
            .csrf(csrf -> csrf.disable())

            // Configurar CORS
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // Sin sesiones — cada petición se autentica con su propio token JWT
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Reglas de autorización
            .authorizeHttpRequests(auth -> auth
                // Rutas públicas — no requieren token
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/api/health").permitAll()
                // Todo lo demás requiere token JWT válido de Keycloak
                .anyRequest().authenticated()
            )

            // Configurar como Resource Server que valida tokens JWT
            // Spring automáticamente descarga las claves públicas de Keycloak
            // y valida la firma del token en cada petición
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(new KeycloakJwtConverter()))
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
