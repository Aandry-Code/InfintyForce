package com.infiniteforce.gym.controller;

import com.infiniteforce.gym.dto.AdminDtos.CrearProductoResponse;
import com.infiniteforce.gym.dto.TiendaDtos.ProductosListResponse;
import com.infiniteforce.gym.service.AdminService;
import com.infiniteforce.gym.service.TiendaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final TiendaService tiendaService;
    private final AdminService adminService;

    @GetMapping
    public ResponseEntity<ProductosListResponse> listarProductos() {
        return ResponseEntity.ok(tiendaService.listarProductosDisponibles());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CrearProductoResponse> crearProducto(
            @RequestParam("nombre") String nombre,
            @RequestParam("categoria") String categoria,
            @RequestParam("precio") BigDecimal precio,
            @RequestParam("stock") Integer stock,
            @RequestParam(value = "imagen", required = false) MultipartFile imagen
    ) {
        CrearProductoResponse response = adminService.crearProducto(nombre, categoria, precio, stock, imagen);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
