package com.aulaglobal.cursos.controller;

import com.aulaglobal.cursos.model.Curso;
import com.aulaglobal.cursos.service.CursoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST del Servicio de Cursos.
 * Expone endpoints HTTP/REST que son consumidos por el API Gateway.
 * Persiste datos en PostgreSQL via JPA (SQL).
 */
@RestController
@RequestMapping("/cursos")
public class CursoController {

    private final CursoService service;

    public CursoController(CursoService service) {
        this.service = service;
    }

    /** Lista todos los cursos disponibles (SELECT en PostgreSQL) */
    @GetMapping
    public List<Curso> listar() {
        System.out.println("[CURSOS] GET /cursos — consultando PostgreSQL");
        return service.listarTodos();
    }

    /** Obtiene un curso específico por ID */
    @GetMapping("/{id}")
    public ResponseEntity<Curso> obtener(@PathVariable Long id) {
        System.out.println("[CURSOS] GET /cursos/" + id);
        return service.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Crea un nuevo curso (INSERT en PostgreSQL).
     * Ejemplo de body:
     * {
     *   "titulo": "Sistemas Distribuidos",
     *   "descripcion": "Curso sobre arquitecturas distribuidas",
     *   "instructor": "Dr. Lopez",
     *   "zonaHoraria": "America/Mexico_City"
     * }
     */
    @PostMapping
    public ResponseEntity<Curso> crear(@RequestBody Curso curso) {
        System.out.println("[CURSOS] POST /cursos — INSERT en PostgreSQL: " + curso.getTitulo());
        Curso creado = service.crear(curso);
        return ResponseEntity.ok(creado);
    }

    /** Inscribe un usuario a un curso (UPDATE en PostgreSQL) */
    @PostMapping("/{cursoId}/inscribir/{usuarioId}")
    public ResponseEntity<?> inscribir(@PathVariable Long cursoId,
                                       @PathVariable Long usuarioId) {
        System.out.println("[CURSOS] Inscribiendo usuario " + usuarioId + " en curso " + cursoId);
        try {
            Curso actualizado = service.inscribirUsuario(cursoId, usuarioId);
            return ResponseEntity.ok(Map.of(
                "mensaje", "Usuario inscrito correctamente",
                "cursoId", cursoId,
                "usuarioId", usuarioId,
                "totalInscritos", actualizado.getUsuariosInscritos().size()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Health check del servicio */
    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
            "servicio", "Servicio de Cursos",
            "puerto", 8081,
            "comunicacion", "REST/HTTP + PostgreSQL SQL",
            "estado", "activo"
        );
    }
}
