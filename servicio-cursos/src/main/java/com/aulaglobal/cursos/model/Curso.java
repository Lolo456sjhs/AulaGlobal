package com.aulaglobal.cursos.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA que representa un Curso en la Base de Datos PostgreSQL.
 * Se persiste en la tabla "cursos" mediante SQL.
 */
@Entity
@Table(name = "cursos")
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(length = 1000)
    private String descripcion;

    private String instructor;

    private String zonaHoraria;   // para sincronización entre zonas horarias

    private LocalDateTime fechaInicio;

    @Enumerated(EnumType.STRING)
    private EstadoCurso estado = EstadoCurso.ACTIVO;

    @ElementCollection
    @CollectionTable(name = "inscripciones", joinColumns = @JoinColumn(name = "curso_id"))
    @Column(name = "usuario_id")
    private List<Long> usuariosInscritos = new ArrayList<>();

    // ── Constructores ────────────────────────────────────
    public Curso() {}

    public Curso(String titulo, String descripcion, String instructor, String zonaHoraria) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.instructor = instructor;
        this.zonaHoraria = zonaHoraria;
        this.fechaInicio = LocalDateTime.now();
    }

    // ── Getters y Setters ────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }

    public String getZonaHoraria() { return zonaHoraria; }
    public void setZonaHoraria(String zonaHoraria) { this.zonaHoraria = zonaHoraria; }

    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDateTime fechaInicio) { this.fechaInicio = fechaInicio; }

    public EstadoCurso getEstado() { return estado; }
    public void setEstado(EstadoCurso estado) { this.estado = estado; }

    public List<Long> getUsuariosInscritos() { return usuariosInscritos; }
    public void setUsuariosInscritos(List<Long> usuariosInscritos) { this.usuariosInscritos = usuariosInscritos; }

    public enum EstadoCurso { ACTIVO, PAUSADO, FINALIZADO }
}
