package com.aulaglobal.eventos.service;

import com.aulaglobal.eventos.model.Evento;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Servicio Publisher de Redis Pub/Sub.
 *
 * Publica eventos en canales Redis para que cualquier suscriptor
 * (otro microservicio, otra instancia) los reciba inmediatamente.
 *
 * Casos de uso en AulaGlobal:
 *  - Iniciar un cuestionario en tiempo real (todos los estudiantes reciben la señal)
 *  - Sincronizar materiales entre instructores y estudiantes en distintas zonas horarias
 *  - Notificar inicio de transmisión en vivo
 */
@Service
public class EventoPublisher {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    // Historial en memoria (simplificado; en producción sería persistente)
    private final List<Evento> historial = Collections.synchronizedList(new ArrayList<>());

    public EventoPublisher(RedisTemplate<String, String> redisTemplate,
                           ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Publica un evento en el canal Redis correspondiente.
     * Todos los suscriptores al canal lo recibirán de forma asíncrona.
     */
    public void publicar(Evento evento, String canal) {
        try {
            String json = objectMapper.writeValueAsString(evento);
            redisTemplate.convertAndSend(canal, json);
            historial.add(evento);
            System.out.println("[REDIS-PUBLISHER] Publicado en canal '" + canal + "': " + evento);
        } catch (JsonProcessingException e) {
            System.err.println("[REDIS-PUBLISHER] Error serializando evento: " + e.getMessage());
            throw new RuntimeException("Error al publicar evento", e);
        }
    }

    /** Publica en el canal general de eventos */
    public void publicarEvento(Evento evento) {
        publicar(evento, RedisConfig.CANAL_EVENTOS);
    }

    /** Publica un evento de cuestionario en tiempo real */
    public void publicarCuestionario(Evento evento) {
        publicar(evento, RedisConfig.CANAL_CUESTIONARIOS);
    }

    /** Publica sincronización de materiales */
    public void publicarSincronizacion(Evento evento) {
        publicar(evento, RedisConfig.CANAL_MATERIALES);
    }

    public List<Evento> getHistorial() {
        return Collections.unmodifiableList(historial);
    }
}
