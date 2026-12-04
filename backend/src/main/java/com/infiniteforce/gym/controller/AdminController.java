package com.infiniteforce.gym.controller;

import com.infiniteforce.gym.dto.AdminDtos.*;
import com.infiniteforce.gym.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardResponse> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboard());
    }

    @PostMapping("/registrar-socio")
    public ResponseEntity<AdminActionResponse> registrarSocio(
            @Valid @RequestBody RegistrarSocioRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.registrarSocio(request));
    }

    @PostMapping("/renovar-membresia")
    public ResponseEntity<AdminActionResponse> renovarMembresia(
            @Valid @RequestBody RenovarMembresiaRequest request
    ) {
        return ResponseEntity.ok(adminService.renovarMembresia(request));
    }

    @PostMapping("/actualizar-stock")
    public ResponseEntity<AdminActionResponse> actualizarStock(
            @Valid @RequestBody ActualizarStockRequest request
    ) {
        return ResponseEntity.ok(adminService.actualizarStock(request));
    }

    @PostMapping("/pedidos/cobrar")
    public ResponseEntity<AdminActionResponse> cobrarPedido(
            @Valid @RequestBody CobrarPedidoRequest request
    ) {
        return ResponseEntity.ok(adminService.cobrarPedido(request));
    }

    @PostMapping("/pedidos/cancelar")
    public ResponseEntity<AdminActionResponse> cancelarPedido(
            @Valid @RequestBody CancelarPedidoRequest request
    ) {
        return ResponseEntity.ok(adminService.cancelarPedido(request));
    }

    @GetMapping("/pedidos/{id}/detalle")
    public ResponseEntity<PedidoDetalleResponse> getPedidoDetalle(@PathVariable Integer id) {
        return ResponseEntity.ok(adminService.getPedidoDetalle(id));
    }
}
