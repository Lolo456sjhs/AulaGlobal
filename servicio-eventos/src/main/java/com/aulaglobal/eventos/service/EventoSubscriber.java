package com.aulaglobal.eventos.service;

import com.aulaglobal.eventos.model.Evento;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

/**
 * Servicio Subscriber de Redis Pub/Sub.
 *
 * Escucha mensajes en los canales Redis de AulaGlobal.
 * Implementa MessageListener de Spring Data Redis.
 *
 * En un sistema distribuido real, múltiples instancias del Servicio de Eventos
 * podrían estar corriendo, y cada una recibiría una copia del mensaje publicado.
 * Esto es lo que permite la escalabilidad horizontal durante MOOCs masivos.
 */
@Component
public class EventoSubscriber implements MessageListener {

    private final ObjectMapper objectMapper;

    public EventoSubscriber(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String canal = new String(message.getChannel());
        String cuerpo = new String(message.getBody());

        System.out.println("[REDIS-SUBSCRIBER] Mensaje recibido en canal: " + canal);

        try {
            Evento evento = objectMapper.readValue(cuerpo, Evento.class);
            procesarEvento(canal, evento);
        } catch (Exception e) {
            System.err.println("[REDIS-SUBSCRIBER] Error deserializando: " + e.getMessage());
        }
    }

    private void procesarEvento(String canal, Evento evento) {
        System.out.println("[REDIS-SUBSCRIBER] Procesando evento tipo='"
                + evento.getTipo() + "' cursoId=" + evento.getCursoId());

        // Lógica según tipo de evento
        switch (canal) {
            case RedisConfig.CANAL_CUESTIONARIOS:
                System.out.println("  → Cuestionario iniciado para curso " + evento.getCursoId()
                        + ": " + evento.getDescripcion());
                break;

            case RedisConfig.CANAL_MATERIALES:
                System.out.println("  → Sincronizando material para zona horaria: "
                        + evento.getZonaHoraria());
                break;

            default: // CANAL_EVENTOS general
                System.out.println("  → Evento general: " + evento.getDescripcion());
                break;
        }
    }
}
