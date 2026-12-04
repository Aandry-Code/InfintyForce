package com.infiniteforce.gym.service;

import com.infiniteforce.gym.dto.AdminDtos.*;
import com.infiniteforce.gym.entity.*;
import com.infiniteforce.gym.exception.BadRequestException;
import com.infiniteforce.gym.exception.ResourceNotFoundException;
import com.infiniteforce.gym.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm");
    private static final long MAX_IMAGE_BYTES = 3L * 1024 * 1024;
    private static final Set<String> CATEGORIAS_VALIDAS = Set.of(
            "Suplementos",
            "Accesorios",
            "Bebidas",
            "Equipamiento",
            "Ropa Deportiva"
    );
    private static final Set<String> EXTENSIONES_VALIDAS = Set.of(".jpg", ".jpeg", ".png", ".webp");

    private final UsuarioRepository usuarioRepository;
    private final MembresiaRepository membresiaRepository;
    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;
    private final PedidoDetalleRepository pedidoDetalleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.uploads.productos-dir:uploads/productos}")
    private String productosUploadDir;

    @Transactional
    public AdminDashboardResponse getDashboard() {
        LocalDate hoy = LocalDate.now();
        membresiaRepository.marcarVencidas(hoy);

        List<Usuario> usuariosEntidad = usuarioRepository.findByRolInOrderByIdDesc(List.of(Rol.SOCIO, Rol.ENTRENADOR));
        List<UsuarioAdminItem> usuarios = usuariosEntidad.stream()
                .map(u -> {
                    Membresia ultima = membresiaRepository.findTopByUsuarioIdOrderByIdDesc(u.getId()).orElse(null);
                    return new UsuarioAdminItem(
                            u.getId(),
                            u.getNombre(),
                            u.getEmail(),
                            u.getRol().getDbValue(),
                            ultima != null ? ultima.getTipo() : "Sin Membresía",
                            ultima != null ? ultima.getEstado() : "Inactiva",
                            ultima != null && ultima.getFechaVencimiento() != null
                                    ? ultima.getFechaVencimiento().format(DATE_FORMATTER)
                                    : "—"
                    );
                })
                .toList();

        List<ProductoAdminItem> productos = productoRepository.findAllByOrderByIdDesc()
                .stream()
                .map(this::toProductoAdminItem)
                .toList();

        List<PedidoAdminItem> pedidos = pedidoRepository.findUltimosPedidosWithUsuario(PageRequest.of(0, 15))
                .stream()
                .map(p -> new PedidoAdminItem(
                        p.getId(),
                        p.getCodigoTicket(),
                        p.getUsuario().getNombre(),
                        p.getUsuario().getEmail(),
                        p.getTotal(),
                        p.getMetodoPago(),
                        p.getEstado().getDbValue(),
                        p.getFechaPedido() != null ? p.getFechaPedido().format(DATETIME_FORMATTER) : ""
                ))
                .toList();

        long totalSocios = usuariosEntidad.stream().filter(u -> u.getRol() == Rol.SOCIO).count();
        long membresiasActivas = membresiaRepository.countSociosActivos(hoy);
        long totalProductos = productos.size();
        long totalUnidadesStock = productos.stream().mapToLong(ProductoAdminItem::stock).sum();
        long pedidosPendientes = pedidoRepository.countByEstado(EstadoPedido.PENDIENTE_DE_PAGO);
        BigDecimal ingresosRecaudados = pedidoRepository.sumTotalByEstado(EstadoPedido.PAGADO);

        return new AdminDashboardResponse(
                true,
                new AdminMetricas(
                        totalSocios,
                        membresiasActivas,
                        totalProductos,
                        totalUnidadesStock,
                        pedidosPendientes,
                        ingresosRecaudados
                ),
                usuarios,
                productos,
                pedidos
        );
    }

    @Transactional
    public AdminActionResponse registrarSocio(RegistrarSocioRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("Ya existe una cuenta registrada con ese correo electrónico.");
        }

        Rol rol;
        try {
            rol = Rol.fromDbValue(request.rol());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Rol no válido. Debe ser 'socio' o 'entrenador'.");
        }
        if (rol != Rol.SOCIO && rol != Rol.ENTRENADOR) {
            throw new BadRequestException("Rol no válido. Debe ser 'socio' o 'entrenador'.");
        }

        String tipoMembresiaInput = request.tipoMembresia().trim();
        if (!"Mensual".equalsIgnoreCase(tipoMembresiaInput) && !"Anual".equalsIgnoreCase(tipoMembresiaInput)) {
            throw new BadRequestException("Tipo de membresía inválido. Debe ser 'Mensual' o 'Anual'.");
        }

        Usuario usuario = Usuario.builder()
                .nombre(request.nombre().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .rol(rol)
                .build();
        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        LocalDate hoy = LocalDate.now();
        LocalDate vencimiento;
        String tipoNombre;
        if (rol == Rol.ENTRENADOR) {
            vencimiento = hoy.plusYears(2);
            tipoNombre = "Staff / Entrenador Oficial";
        } else if ("Anual".equalsIgnoreCase(tipoMembresiaInput)) {
            vencimiento = hoy.plusDays(365);
            tipoNombre = "Membresia Anual VIP";
        } else {
            vencimiento = hoy.plusDays(30);
            tipoNombre = "Membresia Mensual Standard";
        }

        membresiaRepository.save(Membresia.builder()
                .usuario(usuarioGuardado)
                .tipo(tipoNombre)
                .estado("Activa")
                .fechaVencimiento(vencimiento)
                .build());

        return new AdminActionResponse(
                true,
                "Usuario " + usuarioGuardado.getNombre() + " registrado con membresía activa hasta " + vencimiento.format(DATE_FORMATTER) + "."
        );
    }

    @Transactional
    public AdminActionResponse renovarMembresia(RenovarMembresiaRequest request) {
        String tipoInput = request.tipoMembresia().trim();
        int dias;
        String tipoNombre;
        if ("Anual".equalsIgnoreCase(tipoInput)) {
            dias = 365;
            tipoNombre = "Membresia Anual VIP";
        } else if ("Mensual".equalsIgnoreCase(tipoInput)) {
            dias = 30;
            tipoNombre = "Membresia Mensual Standard";
        } else {
            throw new BadRequestException("Tipo de membresía inválido. Debe ser 'Mensual' o 'Anual'.");
        }

        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));

        LocalDate hoy = LocalDate.now();
        Membresia membresia = membresiaRepository.findTopByUsuarioIdOrderByIdDesc(usuario.getId()).orElse(null);

        if (membresia == null) {
            LocalDate nuevaFecha = hoy.plusDays(dias);
            membresiaRepository.save(Membresia.builder()
                    .usuario(usuario)
                    .tipo(tipoNombre)
                    .estado("Activa")
                    .fechaVencimiento(nuevaFecha)
                    .build());
            return new AdminActionResponse(
                    true,
                    "Membresía activada para " + usuario.getNombre() + " hasta " + nuevaFecha.format(DATE_FORMATTER) + "."
            );
        }

        LocalDate base = (membresia.getFechaVencimiento() != null && !membresia.getFechaVencimiento().isBefore(hoy))
                ? membresia.getFechaVencimiento()
                : hoy;
        LocalDate nuevaFecha = base.plusDays(dias);

        membresia.setTipo(tipoNombre);
        membresia.setEstado("Activa");
        membresia.setFechaVencimiento(nuevaFecha);
        membresiaRepository.save(membresia);

        return new AdminActionResponse(
                true,
                "Membresía renovada para " + usuario.getNombre() + " hasta " + nuevaFecha.format(DATE_FORMATTER) + "."
        );
    }

    @Transactional
    public CrearProductoResponse crearProducto(
            String nombre,
            String categoria,
            BigDecimal precio,
            Integer stock,
            MultipartFile imagen
    ) {
        String nombreLimpio = nombre != null ? nombre.trim() : "";
        if (nombreLimpio.length() < 2 || nombreLimpio.length() > 150) {
            throw new BadRequestException("El nombre del producto debe tener entre 2 y 150 caracteres.");
        }
        if (productoRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new BadRequestException("Ya existe un producto con ese nombre.");
        }

        String categoriaLimpia = categoria != null ? categoria.trim() : "";
        if (!CATEGORIAS_VALIDAS.contains(categoriaLimpia)) {
            throw new BadRequestException("Categoría no válida.");
        }

        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0 || precio.compareTo(new BigDecimal("10000")) >= 0) {
            throw new BadRequestException("El precio debe ser mayor a 0 y menor a 10,000.");
        }
        if (stock == null || stock < 0 || stock >= 50000) {
            throw new BadRequestException("El stock debe estar entre 0 y 49,999.");
        }

        String imagenUrl = null;
        if (imagen != null && !imagen.isEmpty()) {
            imagenUrl = guardarImagenProducto(imagen);
        }

        Producto guardado = productoRepository.save(Producto.builder()
                .nombre(nombreLimpio)
                .categoria(categoriaLimpia)
                .precio(precio)
                .stock(stock)
                .imagenUrl(imagenUrl)
                .build());

        return new CrearProductoResponse(
                true,
                "Producto \"" + guardado.getNombre() + "\" creado correctamente.",
                toProductoAdminItem(guardado)
        );
    }

    @Transactional
    public AdminActionResponse actualizarStock(ActualizarStockRequest request) {
        Producto producto = productoRepository.findById(request.productoId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado."));

        producto.setStock(request.stock());
        productoRepository.save(producto);

        return new AdminActionResponse(
                true,
                "Stock de \"" + producto.getNombre() + "\" actualizado a " + request.stock() + " unidades."
        );
    }

    @Transactional
    public AdminActionResponse cobrarPedido(CobrarPedidoRequest request) {
        Pedido pedido = pedidoRepository.findById(request.pedidoId())
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado."));

        if (pedido.getEstado() == EstadoPedido.PAGADO) {
            throw new BadRequestException("Este pedido ya fue cobrado anteriormente.");
        }
        if (pedido.getEstado() == EstadoPedido.CANCELADO) {
            throw new BadRequestException("No se puede cobrar un pedido cancelado.");
        }

        pedido.setEstado(EstadoPedido.PAGADO);
        pedidoRepository.save(pedido);

        return new AdminActionResponse(
                true,
                "Ticket " + pedido.getCodigoTicket() + " marcado como Pagado y entregado."
        );
    }

    @Transactional
    public AdminActionResponse cancelarPedido(CancelarPedidoRequest request) {
        Pedido pedido = pedidoRepository.findById(request.pedidoId())
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado."));

        if (pedido.getEstado() != EstadoPedido.PENDIENTE_DE_PAGO) {
            throw new BadRequestException("Solo se pueden cancelar tickets en estado Pendiente de Pago.");
        }

        List<PedidoDetalle> detalles = pedidoDetalleRepository.findByPedidoIdWithProducto(pedido.getId());
        for (PedidoDetalle det : detalles) {
            Producto producto = productoRepository.findByIdForUpdate(det.getProducto().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto asociado no encontrado."));
            producto.setStock(producto.getStock() + det.getCantidad());
            productoRepository.save(producto);
        }

        pedido.setEstado(EstadoPedido.CANCELADO);
        pedidoRepository.save(pedido);

        return new AdminActionResponse(
                true,
                "Ticket " + pedido.getCodigoTicket() + " cancelado y stock restaurado."
        );
    }

    @Transactional(readOnly = true)
    public PedidoDetalleResponse getPedidoDetalle(Integer pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado."));

        List<PedidoDetalleArticulo> articulos = pedidoDetalleRepository.findByPedidoIdWithProducto(pedidoId)
                .stream()
                .map(det -> new PedidoDetalleArticulo(
                        det.getProducto().getNombre(),
                        det.getProducto().getCategoria(),
                        det.getProducto().getImagenUrl(),
                        det.getCantidad(),
                        det.getPrecioUnitario(),
                        det.getSubtotal()
                ))
                .toList();

        return new PedidoDetalleResponse(
                true,
                pedido.getId(),
                pedido.getCodigoTicket(),
                pedido.getEstado().getDbValue(),
                pedido.getTotal(),
                articulos
        );
    }

    private String guardarImagenProducto(MultipartFile imagen) {
        if (imagen.getSize() > MAX_IMAGE_BYTES) {
            throw new BadRequestException("La imagen supera el límite máximo de 3 MB.");
        }

        String originalName = imagen.getOriginalFilename() != null ? imagen.getOriginalFilename().trim() : "";
        int dotIndex = originalName.lastIndexOf('.');
        String extension = dotIndex >= 0 ? originalName.substring(dotIndex).toLowerCase(Locale.ROOT) : "";
        if (!EXTENSIONES_VALIDAS.contains(extension)) {
            throw new BadRequestException("Formato de imagen no permitido. Usa .jpg, .jpeg, .png o .webp.");
        }

        String filename = "prod_" + UUID.randomUUID().toString().replace("-", "") + extension;
        Path dir = Paths.get(productosUploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
            Path destino = dir.resolve(filename).normalize();
            if (!destino.startsWith(dir)) {
                throw new BadRequestException("Nombre de archivo inválido.");
            }
            Files.copy(imagen.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            return "/img/productos/" + filename;
        } catch (IOException ex) {
            throw new IllegalStateException("Error al guardar la imagen del producto.", ex);
        }
    }

    private ProductoAdminItem toProductoAdminItem(Producto p) {
        return new ProductoAdminItem(
                p.getId(),
                p.getNombre(),
                p.getCategoria(),
                p.getPrecio(),
                p.getStock(),
                p.getImagenUrl()
        );
    }
}
