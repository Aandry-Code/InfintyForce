package com.infiniteforce.gym.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public final class TiendaDtos {

    private TiendaDtos() {
    }

    public record ProductoItem(
            Integer id,
            String nombre,
            String categoria,
            BigDecimal precio,
            Integer stock,
            String imagenUrl
    ) {
    }

    public record ProductosListResponse(
            boolean success,
            List<ProductoItem> productos
    ) {
    }

    public record CheckoutItemRequest(
            @NotNull(message = "El ID del producto es obligatorio.")
            Integer id,
            @NotNull(message = "La cantidad es obligatoria.")
            @Min(value = 1, message = "La cantidad mínima es 1.")
            Integer cantidad
    ) {
    }

    public record CheckoutRequest(
            @NotEmpty(message = "El carrito no puede estar vacío.")
            @Valid
            List<CheckoutItemRequest> items,
            @NotBlank(message = "El método de pago es obligatorio.")
            String metodoPago
    ) {
    }

    public record TicketItemDetalle(
            Integer productoId,
            String nombre,
            Integer cantidad,
            BigDecimal precioUnitario,
            BigDecimal subtotal
    ) {
    }

    public record CheckoutResponse(
            boolean success,
            String codigoTicket,
            BigDecimal total,
            String metodoPago,
            String fecha,
            String socioNombre,
            List<TicketItemDetalle> items
    ) {
    }

    public record PedidoSocioItem(
            Integer id,
            String codigoTicket,
            BigDecimal total,
            String metodoPago,
            String estado,
            String fecha
    ) {
    }

    public record MisPedidosResponse(
            boolean success,
            List<PedidoSocioItem> pedidos
    ) {
    }
}
