package com.aulaglobal.foros.service;

import com.aulaglobal.foros.config.RabbitMQConfig;
import com.aulaglobal.foros.model.MensajeForo;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

/**
 * Productor RabbitMQ — publica mensajes del foro en la cola.
 *
 * Justificación de RabbitMQ vs Redis Pub/Sub para foros:
 *
 * Los foros son ASÍNCRONOS por naturaleza. Un estudiante puede publicar
 * un mensaje a las 2am (zona horaria Asia/Tokyo) y el instructor lo
 * verá cuando se conecte horas después (zona horaria America/Mexico_City).
 *
 * Con Redis Pub/Sub: si no hay nadie escuchando, el mensaje SE PIERDE.
 * Con RabbitMQ: el mensaje queda en la cola hasta que alguien lo consuma,
 * sin importar cuánto tiempo pase. Esto es ENTREGA GARANTIZADA.
 *
 * Esto resuelve el reto de "sincronización entre distintas zonas horarias"
 * del caso de estudio AulaGlobal.
 */
@Service
public class ForoProducer {

    private final RabbitTemplate rabbitTemplate;

    public ForoProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Publica un mensaje en la cola RabbitMQ.
     * RabbitMQ garantiza que el mensaje llegará al consumidor
     * aunque este esté temporalmente caído.
     */
    public void publicarMensaje(MensajeForo mensaje) {
        System.out.println("[RABBITMQ-PRODUCER] Publicando mensaje en cola '"
                + RabbitMQConfig.QUEUE_FOROS + "'");
        System.out.println("  → Usuario: " + mensaje.getUsuario()
                + " | Curso: " + mensaje.getCursoId());
        System.out.println("  → Contenido: " + mensaje.getContenido());

        rabbitTemplate.convertAndSend(
            RabbitMQConfig.EXCHANGE_FOROS,
            RabbitMQConfig.ROUTING_KEY_FOROS,
            mensaje
        );

        System.out.println("[RABBITMQ-PRODUCER] ✅ Mensaje encolado correctamente");
    }
}
