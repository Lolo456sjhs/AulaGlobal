package com.aulaglobal.foros.controller;

import com.aulaglobal.foros.model.MensajeForo;
import com.aulaglobal.foros.repository.MensajeForoRepository;
import com.aulaglobal.foros.service.ForoProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST del Servicio de Foros.
 *
 * Flujo completo de un mensaje:
 *
 *  1. Cliente POST /foros/1/mensaje
 *         ↓
 *  2. ForoController recibe el mensaje
 *         ↓
 *  3. ForoProducer publica en RabbitMQ (cola: foros.mensajes)
 *         ↓  [aquí el cliente ya recibe 202 Accepted — asíncrono]
 *  4. ForoConsumer recibe de la cola (puede ser milisegundos después)
 *         ↓
 *  5. Guarda en PostgreSQL
 *         ↓
 *  6. Cliente GET /foros/1/mensajes → ve el mensaje guardado
 */
@RestController
@RequestMapping("/foros")
@CrossOrigin(origins = "*")
public class ForoController {

    private final ForoProducer producer;
    private final MensajeForoRepository repository;

    public ForoController(ForoProducer producer, MensajeForoRepository repository) {
        this.producer   = producer;
        this.repository = repository;
    }

    /**
     * Publica un mensaje en el foro via RabbitMQ.
     * Responde inmediatamente con 202 Accepted (asíncrono).
     *
     * Body esperado:
     * {
     *   "cursoId": 1,
     *   "usuarioId": 42,
     *   "usuario": "estudiante1",
     *   "contenido": "¿Alguien puede explicar el teorema CAP?"
     * }
     */
    @PostMapping("/{cursoId}/mensaje")
    public ResponseEntity<?> publicarMensaje(@PathVariable Long cursoId,
                                              @RequestBody MensajeForo mensaje) {
        mensaje.setCursoId(cursoId);
        System.out.println("[FOROS] POST mensaje en curso " + cursoId
                + " de " + mensaje.getUsuario());

        // Publicar en cola RabbitMQ (no espera procesamiento)
        producer.publicarMensaje(mensaje);

        // Responde inmediatamente — el procesamiento es asíncrono
        return ResponseEntity.accepted().body(Map.of(
            "mensaje",  "Mensaje encolado en RabbitMQ",
            "cola",     "foros.mensajes",
            "cursoId",  cursoId,
            "usuario",  mensaje.getUsuario(),
            "estado",   "PENDIENTE — será procesado asincrónicamente"
        ));
    }

    /**
     * Obtiene todos los mensajes del foro de un curso.
     * Solo aparecen los mensajes ya procesados por el consumidor.
     */
    @GetMapping("/{cursoId}/mensajes")
    public ResponseEntity<List<MensajeForo>> listarMensajes(@PathVariable Long cursoId) {
        System.out.println("[FOROS] GET mensajes curso " + cursoId + " — query PostgreSQL");
        List<MensajeForo> mensajes = repository.findByCursoIdOrderByTimestampAsc(cursoId);
        return ResponseEntity.ok(mensajes);
    }

    /**
     * Health check del servicio
     */
    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
            "servicio",     "Servicio de Foros",
            "puerto",       8084,
            "comunicacion", "RabbitMQ (cola de mensajes) + PostgreSQL",
            "cola",         "foros.mensajes",
            "exchange",     "foros.exchange",
            "patron",       "Productor/Consumidor asíncrono",
            "estado",       "activo"
        );
    }
}
