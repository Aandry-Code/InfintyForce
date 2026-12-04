package com.infiniteforce.gym.repository;

import com.infiniteforce.gym.entity.EstadoPedido;
import com.infiniteforce.gym.entity.Pedido;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    boolean existsByCodigoTicket(String codigoTicket);

    List<Pedido> findByUsuarioIdOrderByIdDesc(Integer usuarioId);

    long countByEstado(EstadoPedido estado);

    @Query("SELECT COALESCE(SUM(p.total), 0) FROM Pedido p WHERE p.estado = :estado")
    BigDecimal sumTotalByEstado(@Param("estado") EstadoPedido estado);

    @Query("""
            SELECT p FROM Pedido p
            JOIN FETCH p.usuario u
            ORDER BY p.id DESC
            """)
    List<Pedido> findUltimosPedidosWithUsuario(Pageable pageable);
}
