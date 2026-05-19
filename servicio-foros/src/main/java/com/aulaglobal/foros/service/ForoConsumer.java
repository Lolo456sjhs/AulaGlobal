package com.aulaglobal.foros.service;

import com.aulaglobal.foros.config.RabbitMQConfig;
import com.aulaglobal.foros.model.MensajeForo;
import com.aulaglobal.foros.repository.MensajeForoRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

/**
 * Consumidor RabbitMQ — escucha la cola y procesa mensajes.
 *
 * Este componente es la otra mitad del patrón productor/consumidor.
 * Mientras el ForoProducer publica mensajes en la cola, este
 * consumidor los recibe y los persiste en PostgreSQL.
 *
 * Características importantes:
 * - Si este servicio está caído, RabbitMQ ACUMULA los mensajes
 * - Cuando vuelve a arrancar, procesa todos los pendientes en orden
 * - Esto garantiza que NINGÚN mensaje del foro se pierde
 * - Acknowledgment automático: RabbitMQ solo elimina el mensaje
 *   de la cola cuando el consumidor confirma que lo procesó
 */
@Service
public class ForoConsumer {

    private final MensajeForoRepository repository;

    public ForoConsumer(MensajeForoRepository repository) {
        this.repository = repository;
    }

    /**
     * Escucha la cola "foros.mensajes" automáticamente.
     * Spring AMQP llama a este método cada vez que llega un mensaje.
     *
     * El mensaje viene como objeto Java gracias al Jackson2JsonMessageConverter
     * configurado en RabbitMQConfig.
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_FOROS)
    public void procesarMensaje(MensajeForo mensaje) {
        System.out.println("[RABBITMQ-CONSUMER] 📨 Mensaje recibido de la cola '"
                + RabbitMQConfig.QUEUE_FOROS + "'");
        System.out.println("  → Usuario: " + mensaje.getUsuario()
                + " | Curso: " + mensaje.getCursoId());

        try {
            // Marcar como procesado y guardar en PostgreSQL
            mensaje.setEstado(MensajeForo.EstadoMensaje.PROCESADO);
            repository.save(mensaje);

            System.out.println("[RABBITMQ-CONSUMER] ✅ Mensaje guardado en PostgreSQL ID="
                    + mensaje.getId());

        } catch (Exception e) {
            System.err.println("[RABBITMQ-CONSUMER] ❌ Error procesando mensaje: "
                    + e.getMessage());
            // RabbitMQ reintentará el mensaje automáticamente
            throw e;
        }
    }
}
