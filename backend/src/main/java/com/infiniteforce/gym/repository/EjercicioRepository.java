package com.infiniteforce.gym.repository;

import com.infiniteforce.gym.entity.Ejercicio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EjercicioRepository extends JpaRepository<Ejercicio, Integer> {

    Optional<Ejercicio> findByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);

    List<Ejercicio> findAllByOrderByGrupoMuscularAscNombreAsc();
}
