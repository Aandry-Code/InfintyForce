package com.infiniteforce.gym.service;

import com.infiniteforce.gym.dto.TiendaDtos.*;
import com.infiniteforce.gym.entity.*;
import com.infiniteforce.gym.exception.BadRequestException;
import com.infiniteforce.gym.exception.ResourceNotFoundException;
import com.infiniteforce.gym.repository.PedidoDetalleRepository;
import com.infiniteforce.gym.repository.PedidoRepository;
import com.infiniteforce.gym.repository.ProductoRepository;
import com.infiniteforce.gym.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TiendaService {

    private static final DateTimeFormatter FECHA_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm");
    private static final Set<String> METODOS_PAGO_VALIDOS = Set.of(
            "Efectivo en Recepción",
            "Yape / Plin",
            "Tarjeta POS"
    );
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;
    private final PedidoDetalleRepository pedidoDetalleRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public ProductosListResponse listarProductosDisponibles() {
        List<ProductoItem> items = productoRepository.findByStockGreaterThanOrderByIdAsc(0)
                .stream()
                .map(p -> new ProductoItem(
                        p.getId(),
                        p.getNombre(),
                        p.getCategoria(),
                        p.getPrecio(),
                        p.getStock(),
                        p.getImagenUrl()
                ))
                .toList();
        return new ProductosListResponse(true, items);
    }

    @Transactional
    public CheckoutResponse checkout(Integer usuarioId, CheckoutRequest request) {
        String metodoPago = request.metodoPago() != null ? request.metodoPago().trim() : "";
        if (!METODOS_PAGO_VALIDOS.contains(metodoPago)) {
            throw new BadRequestException("Método de pago no válido.");
        }

        Usuario socio = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));

        // Consolidate quantities by product ID to validate exact stock under pessimistic lock
        Map<Integer, Integer> cantidadesPorProducto = new LinkedHashMap<>();
        for (CheckoutItemRequest item : request.items()) {
            cantidadesPorProducto.merge(item.id(), item.cantidad(), Integer::sum);
        }

        List<Producto> productosBloqueados = new ArrayList<>();
        List<TicketItemDetalle> detalleTicket = new ArrayList<>();
        List<PedidoDetalle> detallesEntidad = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Integer, Integer> entry : cantidadesPorProducto.entrySet()) {
            Integer productoId = entry.getKey();
            int cantidad = entry.getValue();

            Producto producto = productoRepository.findByIdForUpdate(productoId)
                    .orElseThrow(() -> new ResourceNotFoundException("Producto con ID " + productoId + " no encontrado."));

            if (producto.getStock() < cantidad) {
                throw new BadRequestException(
                        "Stock insuficiente para \"" + producto.getNombre() + "\". Disponible: " + producto.getStock() + "."
                );
            }

            BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
            total = total.add(subtotal);

            producto.setStock(producto.getStock() - cantidad);
            productosBloqueados.add(producto);

            detalleTicket.add(new TicketItemDetalle(
                    producto.getId(),
                    producto.getNombre(),
                    cantidad,
                    producto.getPrecio(),
                    subtotal
            ));

            detallesEntidad.add(PedidoDetalle.builder()
                    .producto(producto)
                    .cantidad(cantidad)
                    .precioUnitario(producto.getPrecio())
                    .subtotal(subtotal)
                    .build());
        }

        String codigoTicket = generarCodigoUnico();
        LocalDateTime ahora = LocalDateTime.now();

        Pedido pedido = Pedido.builder()
                .codigoTicket(codigoTicket)
                .usuario(socio)
                .total(total)
                .metodoPago(metodoPago)
                .estado(EstadoPedido.PENDIENTE_DE_PAGO)
                .fechaPedido(ahora)
                .build();

        Pedido pedidoGuardado = pedidoRepository.save(pedido);

        for (PedidoDetalle det : detallesEntidad) {
            det.setPedido(pedidoGuardado);
        }
        pedidoDetalleRepository.saveAll(detallesEntidad);
        productoRepository.saveAll(productosBloqueados);

        return new CheckoutResponse(
                true,
                codigoTicket,
                total,
                metodoPago,
                ahora.format(FECHA_FORMATTER),
                socio.getNombre(),
                detalleTicket
        );
    }

    @Transactional(readOnly = true)
    public MisPedidosResponse getMisPedidos(Integer usuarioId) {
        List<PedidoSocioItem> pedidos = pedidoRepository.findByUsuarioIdOrderByIdDesc(usuarioId)
                .stream()
                .map(p -> new PedidoSocioItem(
                        p.getId(),
                        p.getCodigoTicket(),
                        p.getTotal(),
                        p.getMetodoPago(),
                        p.getEstado() != null ? p.getEstado().getDbValue() : "Pendiente de Pago",
                        p.getFechaPedido() != null ? p.getFechaPedido().format(FECHA_FORMATTER) : ""
                ))
                .toList();
        return new MisPedidosResponse(true, pedidos);
    }

    private String generarCodigoUnico() {
        for (int intento = 0; intento < 25; intento++) {
            int numero = 1000 + RANDOM.nextInt(9000);
            String codigo = "IFG-" + numero;
            if (!pedidoRepository.existsByCodigoTicket(codigo)) {
                return codigo;
            }
        }
        throw new IllegalStateException("No se pudo generar un código de ticket único.");
    }
}
