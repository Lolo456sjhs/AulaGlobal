package com.aulaglobal.pizarra.websocket;

import com.aulaglobal.pizarra.model.Trazo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrazoRepository extends JpaRepository<Trazo, Long> {
    List<Trazo> findByCursoIdOrderByTimestampAsc(Long cursoId);
    void deleteByCursoId(Long cursoId);
}
