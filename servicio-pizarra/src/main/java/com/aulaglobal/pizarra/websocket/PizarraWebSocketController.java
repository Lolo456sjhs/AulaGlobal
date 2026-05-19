package com.aulaglobal.pizarra.websocket;

import com.aulaglobal.pizarra.model.Trazo;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador WebSocket/STOMP para la Pizarra Colaborativa.
 *
 * Maneja la concurrencia de múltiples usuarios editando al mismo tiempo:
 * - Cuando un usuario dibuja, el trazo se persiste en PostgreSQL
 * - Luego se hace broadcast a TODOS los clientes conectados al mismo curso
 * - Esto garantiza que todos vean el mismo estado de la pizarra
 *
 * Tipo de comunicación: WebSocket full-duplex (bidireccional y persistente)
 * Justificación: HTTP no sirve porque necesitamos notificaciones en tiempo
 * real sin que el cliente tenga que hacer polling constantemente.
 */
@Controller
public class PizarraWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final TrazoRepository trazoRepository;

    public PizarraWebSocketController(SimpMessagingTemplate messagingTemplate,
                                      TrazoRepository trazoRepository) {
        this.messagingTemplate = messagingTemplate;
        this.trazoRepository = trazoRepository;
    }

    /**
     * Recibe un trazo del cliente y lo difunde a todos en el mismo curso.
     *
     * Flujo:
     *   Cliente A dibuja → /app/pizarra/1 → aquí → broadcast → /topic/pizarra/1
     *   Clientes B, C, D (suscritos a /topic/pizarra/1) reciben el trazo instantáneamente
     */
    @MessageMapping("/pizarra/{cursoId}")
    public void recibirTrazo(@DestinationVariable Long cursoId,
                             @Payload Trazo trazo) {

        trazo.setCursoId(cursoId);
        System.out.println("[PIZARRA-WS] Trazo recibido en curso " + cursoId
                + " de usuario " + trazo.getUsuarioId()
                + " — accion: " + trazo.getAccion());

        // 1. Persistir en PostgreSQL (para recuperar estado al reconectar)
        if (trazo.getAccion() == Trazo.TipoAccion.LIMPIAR) {
            trazoRepository.deleteByCursoId(cursoId);
        } else {
            trazoRepository.save(trazo);
        }

        // 2. Broadcast a todos los clientes suscritos al mismo curso
        messagingTemplate.convertAndSend("/topic/pizarra/" + cursoId, trazo);
        System.out.println("[PIZARRA-WS] Broadcast enviado a /topic/pizarra/" + cursoId);
    }

    /**
     * Endpoint REST: devuelve el historial de trazos de un curso.
     * Útil cuando un cliente nuevo se conecta y necesita el estado actual.
     */
    @RestController
    @RequestMapping("/pizarra")
    @CrossOrigin(origins = "*")
    public static class PizarraRestController {

        private final TrazoRepository trazoRepository;

        public PizarraRestController(TrazoRepository trazoRepository) {
            this.trazoRepository = trazoRepository;
        }

        @GetMapping("/{cursoId}/historial")
        public List<Trazo> historial(@PathVariable Long cursoId) {
            System.out.println("[PIZARRA-REST] GET historial curso " + cursoId + " — query PostgreSQL");
            return trazoRepository.findByCursoIdOrderByTimestampAsc(cursoId);
        }

        @GetMapping("/health")
        public Map<String, Object> health() {
            return Map.of(
                "servicio", "Servicio de Pizarra",
                "puerto", 8082,
                "comunicacion", "WebSocket STOMP + PostgreSQL SQL",
                "websocket", "ws://localhost:8082/ws-pizarra",
                "estado", "activo"
            );
        }
    }
}
