package com.aulaglobal.eventos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ServicioEventosApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServicioEventosApplication.class, args);
        System.out.println("==============================================");
        System.out.println("  AulaGlobal - Servicio de Eventos en :8083");
        System.out.println("  Comunicacion: Redis Pub/Sub (broker)");
        System.out.println("  Canal principal: aulaglobal:eventos");
        System.out.println("==============================================");
    }
}
