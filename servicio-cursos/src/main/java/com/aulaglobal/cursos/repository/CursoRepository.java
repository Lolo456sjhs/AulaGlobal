package com.aulaglobal.cursos.repository;

import com.aulaglobal.cursos.model.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio JPA para acceso SQL a PostgreSQL.
 * Spring Data genera automáticamente las queries SQL.
 */
@Repository
public interface CursoRepository extends JpaRepository<Curso, Long> {
    List<Curso> findByInstructor(String instructor);
    List<Curso> findByEstado(Curso.EstadoCurso estado);
}
