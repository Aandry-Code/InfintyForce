package com.infiniteforce.gym.repository;

import com.infiniteforce.gym.entity.Rol;
import com.infiniteforce.gym.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<Usuario> findByRolInOrderByIdDesc(Collection<Rol> roles);

    @Query("SELECT u FROM Usuario u LEFT JOIN FETCH u.rutinaActiva WHERE u.id = :id")
    Optional<Usuario> findByIdWithRutina(@Param("id") Integer id);
}
