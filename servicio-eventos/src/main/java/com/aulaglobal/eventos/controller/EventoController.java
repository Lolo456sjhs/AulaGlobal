package com.aulaglobal.eventos.controller;

import com.aulaglobal.eventos.model.Evento;
import com.aulaglobal.eventos.service.EventoPublisher;
import com.aulaglobal.eventos.service.RedisConfig;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST del Servicio de Eventos.
 * Recibe solicitudes del API Gateway y las transforma en publicaciones Redis.
 *
 * Flujo completo:
 *   Cliente Web → HTTP POST → API Gateway → HTTP POST → Servicio Eventos
 *   → Redis PUBLISH → todos los suscriptores reciben el evento
 */
@RestController
@RequestMapping("/eventos")
public class EventoController {

    private final EventoPublisher publisher;

    public EventoController(EventoPublisher publisher) {
        this.publisher = publisher;
    }

    /**
     * Publica un evento general.
     * Body ejemplo:
     * {
     *   "tipo": "CLASE_INICIADA",
     *   "cursoId": 1,
     *   "descripcion": "El instructor ha iniciado la clase en vivo",
     *   "zonaHoraria": "America/Mexico_City"
     * }
     */
    @PostMapping("/publicar")
    public ResponseEntity<?> publicar(@RequestBody Evento evento) {
        System.out.println("[EVENTOS] POST /publicar — tipo: " + evento.getTipo());
        publisher.publicarEvento(evento);
        return ResponseEntity.ok(Map.of(
            "mensaje", "Evento publicado en Redis",
            "canal", RedisConfig.CANAL_EVENTOS,
            "tipo", evento.getTipo(),
            "cursoId", evento.getCursoId()
        ));
    }

    /**
     * Inicia un cuestionario en tiempo real.
     * Todos los estudiantes conectados recibirán la señal vía Redis Pub/Sub.
     */
    @PostMapping("/cuestionario/iniciar")
    public ResponseEntity<?> iniciarCuestionario(@RequestBody Evento evento) {
        evento.setTipo("CUESTIONARIO_INICIADO");
        System.out.println("[EVENTOS] Iniciando cuestionario para curso " + evento.getCursoId());
        publisher.publicarCuestionario(evento);
        return ResponseEntity.ok(Map.of(
            "mensaje", "Cuestionario iniciado via Redis Pub/Sub",
            "canal", RedisConfig.CANAL_CUESTIONARIOS,
            "cursoId", evento.getCursoId()
        ));
    }

    /**
     * Sincroniza materiales entre instructores y estudiantes.
     * Especialmente útil para distintas zonas horarias.
     */
    @PostMapping("/materiales/sincronizar")
    public ResponseEntity<?> sincronizarMaterial(@RequestBody Evento evento) {
        evento.setTipo("MATERIAL_SINCRONIZADO");
        System.out.println("[EVENTOS] Sincronizando material — zona: " + evento.getZonaHoraria());
        publisher.publicarSincronizacion(evento);
        return ResponseEntity.ok(Map.of(
            "mensaje", "Material sincronizado via Redis Pub/Sub",
            "canal", RedisConfig.CANAL_MATERIALES,
            "zonaHoraria", evento.getZonaHoraria() != null ? evento.getZonaHoraria() : "UTC"
        ));
    }

    /** Retorna el historial de eventos publicados (en memoria) */
    @GetMapping("/recientes")
    public List<Evento> recientes() {
        return publisher.getHistorial();
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
            "servicio", "Servicio de Eventos",
            "puerto", 8083,
            "comunicacion", "Redis Pub/Sub (broker)",
            "canales", List.of(
                RedisConfig.CANAL_EVENTOS,
                RedisConfig.CANAL_CUESTIONARIOS,
                RedisConfig.CANAL_MATERIALES
            ),
            "estado", "activo"
        );
    }
}
