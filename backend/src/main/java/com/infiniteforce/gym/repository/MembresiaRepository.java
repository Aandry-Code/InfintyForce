package com.infiniteforce.gym.repository;

import com.infiniteforce.gym.entity.Membresia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface MembresiaRepository extends JpaRepository<Membresia, Integer> {

    Optional<Membresia> findTopByUsuarioIdOrderByIdDesc(Integer usuarioId);

    @Query("""
            SELECT COUNT(DISTINCT m.usuario.id) FROM Membresia m
            WHERE m.estado = 'Activa' AND m.fechaVencimiento >= :today
            """)
    long countSociosActivos(@Param("today") LocalDate today);

    @Modifying
    @Query("""
            UPDATE Membresia m SET m.estado = 'Vencida'
            WHERE m.estado = 'Activa' AND m.fechaVencimiento < :today
            """)
    int marcarVencidas(@Param("today") LocalDate today);
}
