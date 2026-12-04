package com.infiniteforce.gym.controller;

import com.infiniteforce.gym.dto.NutricionDtos;
import com.infiniteforce.gym.security.CustomUserDetails;
import com.infiniteforce.gym.service.NutricionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/nutricion")
@RequiredArgsConstructor
public class NutricionController {

    private final NutricionService nutricionService;

    @GetMapping("/biometria")
    public ResponseEntity<NutricionDtos.BiometriaResponse> getBiometria(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(nutricionService.getBiometria(userDetails.getId()));
    }

    @PostMapping("/actualizar-biometria")
    public ResponseEntity<NutricionDtos.BiometriaResponse> actualizarBiometria(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody NutricionDtos.ActualizarBiometriaRequest request
    ) {
        return ResponseEntity.ok(nutricionService.actualizarBiometria(userDetails.getId(), request));
    }
}
