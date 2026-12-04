package com.infiniteforce.gym.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public final class AdminDtos {

    private AdminDtos() {
    }

    public record AdminMetricas(
            long totalSocios,
            long membresiasActivas,
            long totalProductos,
            long totalUnidadesStock,
            long pedidosPendientes,
            BigDecimal ingresosRecaudados
    ) {
    }

    public record UsuarioAdminItem(
            Integer id,
            String nombre,
            String email,
            String rol,
            String membresiaTipo,
            String membresiaEstado,
            String fechaVencimiento
    ) {
    }

    public record ProductoAdminItem(
            Integer id,
            String nombre,
            String categoria,
            BigDecimal precio,
            Integer stock,
            String imagenUrl
    ) {
    }

    public record PedidoAdminItem(
            Integer id,
            String codigoTicket,
            String socioNombre,
            String socioEmail,
            BigDecimal total,
            String metodoPago,
            String estado,
            String fecha
    ) {
    }

    public record AdminDashboardResponse(
            boolean success,
            AdminMetricas metricas,
            List<UsuarioAdminItem> usuarios,
            List<ProductoAdminItem> productos,
            List<PedidoAdminItem> pedidos
    ) {
    }

    public record RegistrarSocioRequest(
            @NotBlank(message = "El nombre es obligatorio.")
            @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres.")
            String nombre,
            @NotBlank(message = "El email es obligatorio.")
            @Email(message = "El formato del correo electrónico no es válido.")
            String email,
            @NotBlank(message = "La contraseña es obligatoria.")
            @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres.")
            String password,
            @NotBlank(message = "El rol es obligatorio.")
            String rol,
            @NotBlank(message = "El tipo de membresía es obligatorio.")
            String tipoMembresia
    ) {
    }

    public record RenovarMembresiaRequest(
            @NotNull(message = "El ID del usuario es obligatorio.")
            Integer usuarioId,
            @NotBlank(message = "El tipo de membresía es obligatorio.")
            String tipoMembresia
    ) {
    }

    public record ActualizarStockRequest(
            @NotNull(message = "El ID del producto es obligatorio.")
            Integer productoId,
            @NotNull(message = "El stock es obligatorio.")
            @Min(value = 0, message = "El stock no puede ser negativo.")
            @Max(value = 50000, message = "El stock máximo permitido es 50000.")
            Integer stock
    ) {
    }

    public record CobrarPedidoRequest(
            @NotNull(message = "El ID del pedido es obligatorio.")
            Integer pedidoId
    ) {
    }

    public record CancelarPedidoRequest(
            @NotNull(message = "El ID del pedido es obligatorio.")
            Integer pedidoId
    ) {
    }

    public record PedidoDetalleArticulo(
            String nombre,
            String categoria,
            String imagenUrl,
            Integer cantidad,
            BigDecimal precioUnitario,
            BigDecimal subtotal
    ) {
    }

    public record PedidoDetalleResponse(
            boolean success,
            Integer pedidoId,
            String codigoTicket,
            String estado,
            BigDecimal total,
            List<PedidoDetalleArticulo> articulos
    ) {
    }

    public record CrearProductoResponse(
            boolean success,
            String message,
            ProductoAdminItem producto
    ) {
    }

    public record AdminActionResponse(
            boolean success,
            String message
    ) {
    }
}
