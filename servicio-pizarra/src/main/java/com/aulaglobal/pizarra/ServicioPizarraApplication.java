package com.aulaglobal.pizarra;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ServicioPizarraApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServicioPizarraApplication.class, args);
        System.out.println("==============================================");
        System.out.println("  AulaGlobal - Servicio de Pizarra en :8082");
        System.out.println("  Comunicacion: WebSocket (ws://localhost:8082/ws-pizarra)");
        System.out.println("  Suscribirse : /topic/pizarra/{cursoId}");
        System.out.println("  Publicar    : /app/pizarra/{cursoId}");
        System.out.println("==============================================");
    }
}
