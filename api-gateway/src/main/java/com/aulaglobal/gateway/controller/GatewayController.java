package com.aulaglobal.gateway.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Gateway Controller con SSO integrado.
 * Ahora cada petición tiene usuario autenticado via Keycloak JWT.
 */
@RestController
@RequestMapping("/api")
public class GatewayController {

    @Value("${aulaglobal.cursos.url}")
    private String cursosUrl;

    @Value("${aulaglobal.pizarra.url}")
    private String pizarraUrl;

    @Value("${aulaglobal.eventos.url}")
    private String eventosUrl;
    
    @Value("${aulaglobal.foros.url}")
    private String forosUrl;
    
    

    private final RestTemplate restTemplate = new RestTemplate();

    // ─────────────────────────────────────────────
    //  PROXY → SERVICIO DE CURSOS
    // ─────────────────────────────────────────────

    @GetMapping("/cursos")
    public ResponseEntity<?> listarCursos(@AuthenticationPrincipal Jwt jwt) {
        log("GET /api/cursos", jwt);
        return restTemplate.getForEntity(cursosUrl + "/cursos", Object.class);
    }

    @GetMapping("/cursos/{id}")
    public ResponseEntity<?> obtenerCurso(@PathVariable Long id,
                                           @AuthenticationPrincipal Jwt jwt) {
        log("GET /api/cursos/" + id, jwt);
        return restTemplate.getForEntity(cursosUrl + "/cursos/" + id, Object.class);
    }

    @PostMapping("/cursos")
    public ResponseEntity<?> crearCurso(@RequestBody Map<String, Object> body,
                                         @AuthenticationPrincipal Jwt jwt) {
        log("POST /api/cursos", jwt);
        return restTemplate.postForEntity(cursosUrl + "/cursos", body, Object.class);
    }

    @PostMapping("/cursos/{cursoId}/inscribir/{usuarioId}")
    public ResponseEntity<?> inscribir(@PathVariable Long cursoId,
                                        @PathVariable Long usuarioId,
                                        @AuthenticationPrincipal Jwt jwt) {
        log("POST /api/cursos/" + cursoId + "/inscribir/" + usuarioId, jwt);
        return restTemplate.postForEntity(
            cursosUrl + "/cursos/" + cursoId + "/inscribir/" + usuarioId,
            null, Object.class);
    }

    // ─────────────────────────────────────────────
    //  PROXY → SERVICIO DE EVENTOS
    // ─────────────────────────────────────────────

    @PostMapping("/eventos/publicar")
    public ResponseEntity<?> publicarEvento(@RequestBody Map<String, Object> body,
                                             @AuthenticationPrincipal Jwt jwt) {
        log("POST /api/eventos/publicar", jwt);
        return restTemplate.postForEntity(eventosUrl + "/eventos/publicar", body, Object.class);
    }

    @GetMapping("/eventos/recientes")
    public ResponseEntity<?> eventosRecientes(@AuthenticationPrincipal Jwt jwt) {
        log("GET /api/eventos/recientes", jwt);
        return restTemplate.getForEntity(eventosUrl + "/eventos/recientes", Object.class);
    }

    
    
    @PostMapping("/foros/{cursoId}/mensaje")
public ResponseEntity<?> publicarMensajeForo(@PathVariable Long cursoId,
                                              @RequestBody Map<String, Object> body,
                                              @AuthenticationPrincipal Jwt jwt) {
    log("POST /api/foros/" + cursoId + "/mensaje", jwt);
    return restTemplate.postForEntity(
        forosUrl + "/foros/" + cursoId + "/mensaje", body, Object.class);
}

@GetMapping("/foros/{cursoId}/mensajes")
public ResponseEntity<?> listarMensajesForo(@PathVariable Long cursoId,
                                             @AuthenticationPrincipal Jwt jwt) {
    log("GET /api/foros/" + cursoId + "/mensajes", jwt);
    return restTemplate.getForEntity(
        forosUrl + "/foros/" + cursoId + "/mensajes", Object.class);
}
    
    // ─────────────────────────────────────────────
    //  HEALTH CHECK
    // ─────────────────────────────────────────────

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
            "servicio", "API Gateway",
            "estado",   "activo",
            "sso",      "Keycloak 26 — realm: aulaglobal",
            "puerto",   8080
        ));
    }

    // Imprime en consola quién hizo cada petición
    private void log(String ruta, Jwt jwt) {
        String usuario = jwt != null
            ? jwt.getClaimAsString("preferred_username")
            : "anónimo";
        System.out.println("[API-GATEWAY] " + ruta + " — usuario: " + usuario);
    }
    
  
}
