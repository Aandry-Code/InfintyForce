package com.infiniteforce.gym.repository;

import com.infiniteforce.gym.entity.PedidoDetalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PedidoDetalleRepository extends JpaRepository<PedidoDetalle, Integer> {

    @Query("""
            SELECT pd FROM PedidoDetalle pd
            JOIN FETCH pd.producto prod
            WHERE pd.pedido.id = :pedidoId
            ORDER BY pd.id ASC
            """)
    List<PedidoDetalle> findByPedidoIdWithProducto(@Param("pedidoId") Integer pedidoId);
}
