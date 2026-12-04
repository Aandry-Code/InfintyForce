package com.infiniteforce.gym.controller;

import com.infiniteforce.gym.dto.TiendaDtos.*;
import com.infiniteforce.gym.security.CustomUserDetails;
import com.infiniteforce.gym.service.TiendaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tienda")
@RequiredArgsConstructor
public class TiendaController {

    private final TiendaService tiendaService;

    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponse> checkout(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CheckoutRequest request
    ) {
        CheckoutResponse response = tiendaService.checkout(userDetails.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/mis-pedidos")
    public ResponseEntity<MisPedidosResponse> misPedidos(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(tiendaService.getMisPedidos(userDetails.getId()));
    }
}
