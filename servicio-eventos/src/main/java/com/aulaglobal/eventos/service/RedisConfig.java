package com.aulaglobal.eventos.service;

import com.aulaglobal.eventos.model.Evento;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.*;
import org.springframework.data.redis.serializer.*;

/**
 * Configuración de Redis para el patrón Pub/Sub.
 *
 * Justificación del patrón Pub/Sub con Redis:
 * - Los eventos (cuestionarios, sincronización de materiales) son asíncronos
 * - Múltiples servicios pueden suscribirse al mismo canal
 * - Redis actúa como message broker ligero sin necesidad de Kafka/RabbitMQ
 * - Ideal para escalabilidad horizontal: nuevas instancias se suscriben automáticamente
 */
@Configuration
public class RedisConfig {

    public static final String CANAL_EVENTOS = "aulaglobal:eventos";
    public static final String CANAL_CUESTIONARIOS = "aulaglobal:cuestionarios";
    public static final String CANAL_MATERIALES = "aulaglobal:materiales";

    @Bean
    public RedisTemplate<String, String> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());
        return template;
    }

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return mapper;
    }

    @Bean
    public RedisMessageListenerContainer container(RedisConnectionFactory factory,
                                                    EventoSubscriber subscriber) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(factory);

        // Suscribirse a todos los canales de AulaGlobal
        container.addMessageListener(subscriber, new PatternTopic("aulaglobal:*"));

        System.out.println("[REDIS] Suscrito a canales: aulaglobal:*");
        return container;
    }
}
