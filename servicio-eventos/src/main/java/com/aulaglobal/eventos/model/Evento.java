package com.aulaglobal.eventos.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

/**
 * Representa un evento del sistema AulaGlobal publicado via Redis Pub/Sub.
 *
 * Tipos de eventos:
 *   - CUESTIONARIO_INICIADO  : instructor inicia un quiz en tiempo real
 *   - MATERIAL_SINCRONIZADO  : nuevo material disponible para estudiantes
 *   - CLASE_INICIADA         : la transmisión en vivo comenzó
 *   - FORO_NUEVO_POST        : nueva actividad en foros asíncronos
 *   - ESTUDIANTE_CONECTADO   : un estudiante se unió al curso
 */
public class Evento {

    private String tipo;
    private Long cursoId;
    private Long usuarioId;
    private String descripcion;
    private Object datos;           // payload flexible por tipo de evento

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp = LocalDateTime.now();

    private String zonaHoraria;    // para sincronización entre zonas horarias

    // ── Constructores ────────────────────────────────────
    public Evento() {}

    public Evento(String tipo, Long cursoId, String descripcion) {
        this.tipo = tipo;
        this.cursoId = cursoId;
        this.descripcion = descripcion;
        this.timestamp = LocalDateTime.now();
    }

    // ── Getters y Setters ────────────────────────────────
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public Long getCursoId() { return cursoId; }
    public void setCursoId(Long cursoId) { this.cursoId = cursoId; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Object getDatos() { return datos; }
    public void setDatos(Object datos) { this.datos = datos; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getZonaHoraria() { return zonaHoraria; }
    public void setZonaHoraria(String zonaHoraria) { this.zonaHoraria = zonaHoraria; }

    @Override
    public String toString() {
        return "Evento{tipo='" + tipo + "', cursoId=" + cursoId
                + ", descripcion='" + descripcion + "', timestamp=" + timestamp + "}";
    }
}
