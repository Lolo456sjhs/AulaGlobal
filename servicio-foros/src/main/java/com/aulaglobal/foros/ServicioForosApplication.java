package com.aulaglobal.foros;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ServicioForosApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServicioForosApplication.class, args);
        System.out.println("==============================================");
        System.out.println("  AulaGlobal - Servicio de Foros en :8084");
        System.out.println("  Comunicacion: RabbitMQ (cola de mensajes)");
        System.out.println("  Cola: foros.mensajes");
        System.out.println("==============================================");
    }
}
