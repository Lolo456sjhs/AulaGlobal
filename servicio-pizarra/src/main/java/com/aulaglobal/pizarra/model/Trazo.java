package com.aulaglobal.pizarra.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Representa un trazo en la pizarra colaborativa.
 * Se persiste en PostgreSQL para poder recuperar el estado
 * de la pizarra cuando un nuevo usuario se une al curso.
 *
 * Cada trazo contiene coordenadas, color y el usuario que lo realizó.
 */
@Entity
@Table(name = "trazos_pizarra")
public class Trazo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long cursoId;

    private Long usuarioId;

    // Coordenadas del trazo
    private Double x1, y1, x2, y2;

    private String color;
    private Integer grosor;

    @Enumerated(EnumType.STRING)
    private TipoAccion accion = TipoAccion.DIBUJAR;

    // Timestamp para sincronización sin reloj global (orden causal)
    private LocalDateTime timestamp;

    // ── Constructor ──────────────────────────────────────
    public Trazo() {
        this.timestamp = LocalDateTime.now();
    }

    // ── Getters y Setters ────────────────────────────────
    public Long getId() { return id; }
    public Long getCursoId() { return cursoId; }
    public void setCursoId(Long cursoId) { this.cursoId = cursoId; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public Double getX1() { return x1; }
    public void setX1(Double x1) { this.x1 = x1; }

    public Double getY1() { return y1; }
    public void setY1(Double y1) { this.y1 = y1; }

    public Double getX2() { return x2; }
    public void setX2(Double x2) { this.x2 = x2; }

    public Double getY2() { return y2; }
    public void setY2(Double y2) { this.y2 = y2; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public Integer getGrosor() { return grosor; }
    public void setGrosor(Integer grosor) { this.grosor = grosor; }

    public TipoAccion getAccion() { return accion; }
    public void setAccion(TipoAccion accion) { this.accion = accion; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public enum TipoAccion { DIBUJAR, BORRAR, LIMPIAR }
}
