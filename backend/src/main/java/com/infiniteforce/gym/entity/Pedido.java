package com.infiniteforce.gym.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pedidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "codigo_ticket", nullable = false, unique = true, length = 25)
    private String codigoTicket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "metodo_pago", nullable = false, length = 50)
    @Builder.Default
    private String metodoPago = "Efectivo en Recepción";

    @Convert(converter = EstadoPedidoConverter.class)
    @Column(nullable = false, columnDefinition = "ENUM('Pendiente de Pago','Pagado','Cancelado')")
    @Builder.Default
    private EstadoPedido estado = EstadoPedido.PENDIENTE_DE_PAGO;

    @Column(name = "fecha_pedido", updatable = false)
    @Builder.Default
    private LocalDateTime fechaPedido = LocalDateTime.now();
}
