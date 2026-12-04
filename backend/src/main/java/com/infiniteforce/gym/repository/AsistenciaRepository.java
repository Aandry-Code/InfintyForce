package com.infiniteforce.gym.repository;

import com.infiniteforce.gym.entity.Asistencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Integer> {

    long countByUsuarioIdAndFechaBetween(Integer usuarioId, LocalDateTime start, LocalDateTime end);

    Optional<Asistencia> findTopByUsuarioIdOrderByFechaDesc(Integer usuarioId);

    Optional<Asistencia> findFirstByUsuarioIdAndFechaBetweenOrderByFechaAsc(
            Integer usuarioId,
            LocalDateTime start,
            LocalDateTime end
    );

    List<Asistencia> findByUsuarioIdAndFechaBetweenOrderByFechaAsc(
            Integer usuarioId,
            LocalDateTime start,
            LocalDateTime end
    );

    void deleteByUsuarioIdAndFechaBetween(Integer usuarioId, LocalDateTime start, LocalDateTime end);
}
