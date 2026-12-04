package com.infiniteforce.gym.repository;

import com.infiniteforce.gym.entity.RutinaDetalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RutinaDetalleRepository extends JpaRepository<RutinaDetalle, Integer> {

    @Query("""
            SELECT rd FROM RutinaDetalle rd
            JOIN FETCH rd.ejercicio e
            WHERE rd.rutina.id = :rutinaId
            ORDER BY rd.id ASC
            """)
    List<RutinaDetalle> findByRutinaIdWithEjercicio(@Param("rutinaId") Integer rutinaId);

    @Query("""
            SELECT rd FROM RutinaDetalle rd
            JOIN FETCH rd.rutina r
            JOIN FETCH rd.ejercicio e
            ORDER BY rd.id ASC
            """)
    List<RutinaDetalle> findAllWithRutinaAndEjercicio();
}
