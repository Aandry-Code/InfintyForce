package com.infiniteforce.gym.repository;

import com.infiniteforce.gym.entity.Rutina;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RutinaRepository extends JpaRepository<Rutina, Integer> {

    Optional<Rutina> findTopByOrderByIdAsc();

    Optional<Rutina> findByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);

    List<Rutina> findAllByOrderByIdAsc();
}
