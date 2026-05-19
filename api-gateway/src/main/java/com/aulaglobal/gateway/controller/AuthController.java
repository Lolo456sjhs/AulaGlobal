package com.aulaglobal.gateway.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Controlador de autenticación SSO.
 *
 * Expone endpoints para que el Cliente Web pueda:
 *  1. Obtener un token JWT de Keycloak (login)
 *  2. Ver la información del usuario autenticado
 *  3. Cerrar sesión (logout)
 *
 * El cliente envía usuario y contraseña → este controlador los reenvía
 * a Keycloak → Keycloak valida y devuelve el token JWT.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    // ── Reemplaza TU_CLIENT_SECRET con el secret de 32 caracteres de Keycloak ──
    private static final String CLIENT_SECRET = "i73MnGucfPVmcWWNlIpyZI2x4U9MLgh4";
    private static final String CLIENT_ID     = "aulaglobal-app";
    private static final String KEYCLOAK_URL  =
        "http://localhost:8180/realms/aulaglobal/protocol/openid-connect/token";

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Login SSO — obtiene token JWT de Keycloak.
     *
     * El cliente manda: { "username": "estudiante1", "password": "password123" }
     * Este endpoint reenvía las credenciales a Keycloak usando OAuth2 Password Flow
     * y devuelve el access_token al cliente.
     *
     * Ejemplo de respuesta:
     * {
     *   "access_token": "eyJhbGciOiJSUzI1NiIs...",
     *   "expires_in": 300,
     *   "token_type": "Bearer"
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        System.out.println("[AUTH-SSO] Login request para usuario: " + username);

        // Construir la petición OAuth2 Password Grant hacia Keycloak
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type",    "password");
        body.add("client_id",     CLIENT_ID);
        body.add("client_secret", CLIENT_SECRET);
        body.add("username",      username);
        body.add("password",      password);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        try {
            // Enviar a Keycloak y recibir el token JWT
            ResponseEntity<Map> response = restTemplate.postForEntity(
                KEYCLOAK_URL, request, Map.class);

            System.out.println("[AUTH-SSO] Token JWT obtenido para: " + username);
            return ResponseEntity.ok(response.getBody());

        } catch (Exception e) {
            System.err.println("[AUTH-SSO] Error de autenticación: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Credenciales incorrectas"));
        }
    }

    /**
     * Devuelve la información del usuario autenticado extraída del JWT.
     * Solo funciona si el cliente manda el token en el header Authorization.
     *
     * El token JWT de Keycloak contiene: username, email, roles, etc.
     */
    @GetMapping("/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal Jwt jwt) {
        System.out.println("[AUTH-SSO] Info solicitada para: "
            + jwt.getClaimAsString("preferred_username"));

        return ResponseEntity.ok(Map.of(
            "id",       jwt.getSubject(),
            "username", jwt.getClaimAsString("preferred_username"),
            "email",    jwt.getClaimAsString("email") != null
                            ? jwt.getClaimAsString("email") : "N/A",
            "roles",    jwt.getClaimAsMap("realm_access"),
            "expira",   jwt.getExpiresAt()
        ));
    }

    /**
     * Health check público (no requiere token)
     */
    @GetMapping("/status")
    public ResponseEntity<?> status() {
        return ResponseEntity.ok(Map.of(
            "sso",      "Keycloak 26",
            "realm",    "aulaglobal",
            "cliente",  CLIENT_ID,
            "estado",   "activo"
        ));
    }
}
