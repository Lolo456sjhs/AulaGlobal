package com.aulaglobal.foros.repository;

import com.aulaglobal.foros.model.MensajeForo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MensajeForoRepository extends JpaRepository<MensajeForo, Long> {
    List<MensajeForo> findByCursoIdOrderByTimestampAsc(Long cursoId);
}
