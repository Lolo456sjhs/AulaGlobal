package com.aulaglobal.foros.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Configuración de RabbitMQ para el Servicio de Foros.
 *
 * Arquitectura de colas:
 *
 *  Publisher (ForoController)
 *       ↓ publica mensaje
 *  Exchange: foros.exchange (Direct Exchange)
 *       ↓ enruta según routing key
 *  Cola: foros.mensajes
 *       ↓ entrega garantizada (persiste hasta que se consuma)
 *  Consumer (ForoConsumer)
 *       ↓ procesa y guarda en PostgreSQL
 *
 * Diferencia clave con Redis Pub/Sub:
 * - Si el consumidor está caído, RabbitMQ GUARDA el mensaje en la cola
 * - Cuando el consumidor vuelve, recibe todos los mensajes pendientes
 * - Con Redis Pub/Sub esos mensajes se hubieran perdido
 *
 * Esto es especialmente útil para foros ASÍNCRONOS donde el mensaje
 * debe llegar aunque el destinatario no esté conectado en ese momento.
 */
@Configuration
public class RabbitMQConfig {

    // Nombres de colas y exchange
    public static final String QUEUE_FOROS        = "foros.mensajes";
    public static final String QUEUE_FOROS_DEAD   = "foros.mensajes.dead"; // mensajes fallidos
    public static final String EXCHANGE_FOROS     = "foros.exchange";
    public static final String ROUTING_KEY_FOROS  = "foro.mensaje.nuevo";

    /**
     * Cola principal de mensajes del foro.
     * durable=true: sobrevive reinicios de RabbitMQ
     */
    @Bean
    public Queue queueForos() {
        return QueueBuilder.durable(QUEUE_FOROS)
                .withArgument("x-dead-letter-exchange", EXCHANGE_FOROS)
                .withArgument("x-dead-letter-routing-key", "foro.mensaje.dead")
                .build();
    }

    /**
     * Cola de mensajes fallidos (Dead Letter Queue).
     * Si un mensaje falla 3 veces, va aquí en lugar de perderse.
     */
    @Bean
    public Queue queueForosDead() {
        return QueueBuilder.durable(QUEUE_FOROS_DEAD).build();
    }

    /**
     * Exchange de tipo Direct: enruta mensajes según la routing key exacta.
     */
    @Bean
    public DirectExchange forosExchange() {
        return new DirectExchange(EXCHANGE_FOROS);
    }

    /**
     * Binding: conecta la cola con el exchange usando la routing key.
     */
    @Bean
    public Binding bindingForos(Queue queueForos, DirectExchange forosExchange) {
        return BindingBuilder
                .bind(queueForos)
                .to(forosExchange)
                .with(ROUTING_KEY_FOROS);
    }

    /**
     * Convierte objetos Java a JSON para enviarlos por RabbitMQ.
     */
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * Template configurado con el conversor JSON.
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
    @Bean
public ObjectMapper objectMapper() {
    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());
    mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    return mapper;
}
}
