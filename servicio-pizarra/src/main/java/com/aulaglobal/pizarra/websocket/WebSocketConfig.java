package com.aulaglobal.pizarra.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

/**
 * Configuración del servidor WebSocket con protocolo STOMP.
 *
 * Flujo de comunicación:
 *  1. Cliente conecta a ws://localhost:8082/ws-pizarra
 *  2. Cliente se suscribe a /topic/pizarra/{cursoId}
 *  3. Cliente envía trazos a /app/pizarra/{cursoId}
 *  4. El servidor hace broadcast a todos los suscritos al mismo curso
 *
 * Esto implementa la edición colaborativa en tiempo real (concurrencia
 * de múltiples usuarios editando la misma pizarra simultáneamente).
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Broker en memoria: distribuye mensajes a los suscriptores
        config.enableSimpleBroker("/topic");
        // Prefijo para mensajes que van al controlador
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Endpoint WebSocket al que se conectan los clientes
        registry.addEndpoint("/ws-pizarra")
                .setAllowedOriginPatterns("*")
                .withSockJS(); // fallback para navegadores sin WebSocket nativo
    }
}
