package com.aulaglobal.cursos.service;

import com.aulaglobal.cursos.model.Curso;
import com.aulaglobal.cursos.repository.CursoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CursoService {

    private final CursoRepository repo;

    public CursoService(CursoRepository repo) {
        this.repo = repo;
    }

    public List<Curso> listarTodos() {
        return repo.findAll();
    }

    public Optional<Curso> buscarPorId(Long id) {
        return repo.findById(id);
    }

    @Transactional
    public Curso crear(Curso curso) {
        return repo.save(curso);
    }

    @Transactional
    public Curso inscribirUsuario(Long cursoId, Long usuarioId) {
        Curso curso = repo.findById(cursoId)
            .orElseThrow(() -> new RuntimeException("Curso no encontrado: " + cursoId));
        if (!curso.getUsuariosInscritos().contains(usuarioId)) {
            curso.getUsuariosInscritos().add(usuarioId);
            repo.save(curso);
        }
        return curso;
    }
}
