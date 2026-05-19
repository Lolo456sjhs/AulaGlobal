package com.aulaglobal.cursos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ServicioCursosApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServicioCursosApplication.class, args);
        System.out.println("==============================================");
        System.out.println("  AulaGlobal - Servicio de Cursos en :8081");
        System.out.println("  Comunicacion: REST/HTTP + PostgreSQL (SQL)");
        System.out.println("==============================================");
    }
}
