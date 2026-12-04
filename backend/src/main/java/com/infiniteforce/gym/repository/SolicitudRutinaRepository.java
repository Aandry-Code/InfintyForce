package com.infiniteforce.gym.repository;

import com.infiniteforce.gym.entity.SolicitudRutina;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SolicitudRutinaRepository extends JpaRepository<SolicitudRutina, Integer> {

    @Query("""
            SELECT sr FROM SolicitudRutina sr
            LEFT JOIN FETCH sr.rutina r
            WHERE sr.usuario.id = :usuarioId
            ORDER BY sr.id DESC
            """)
    List<SolicitudRutina> findByUsuarioIdWithRutinaOrderByIdDesc(@Param("usuarioId") Integer usuarioId);

    boolean existsByUsuarioIdAndEstado(Integer usuarioId, String estado);

    long countByEstado(String estado);

    @Query("""
            SELECT COUNT(sr) FROM SolicitudRutina sr
            WHERE sr.estado = 'Aprobada'
              AND sr.fechaSolicitud >= :inicioMes
              AND sr.fechaSolicitud < :finMes
            """)
    long countAprobadasEnMes(@Param("inicioMes") LocalDateTime inicioMes,
                             @Param("finMes") LocalDateTime finMes);

    @Query("""
            SELECT sr FROM SolicitudRutina sr
            JOIN FETCH sr.usuario u
            WHERE sr.estado = 'Pendiente'
            ORDER BY sr.id ASC
            """)
    List<SolicitudRutina> findPendientesWithUsuarioOrderByIdAsc();

    @Query("""
            SELECT sr FROM SolicitudRutina sr
            JOIN FETCH sr.usuario u
            LEFT JOIN FETCH sr.rutina r
            WHERE sr.estado IN ('Aprobada', 'Rechazada')
            ORDER BY sr.id DESC
            """)
    List<SolicitudRutina> findHistorialProcesadas(Pageable pageable);
}
