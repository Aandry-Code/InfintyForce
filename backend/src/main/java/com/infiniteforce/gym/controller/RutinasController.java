package com.infiniteforce.gym.controller;

import com.infiniteforce.gym.dto.RutinasDtos.*;
import com.infiniteforce.gym.security.CustomUserDetails;
import com.infiniteforce.gym.service.RutinasService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rutinas")
@RequiredArgsConstructor
public class RutinasController {

    private final RutinasService rutinasService;

    @GetMapping("/mi-plan")
    public ResponseEntity<MiPlanResponse> getMiPlan(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(rutinasService.getMiPlan(userDetails.getId()));
    }

    @GetMapping("/solicitudes")
    public ResponseEntity<SolicitudesSocioResponse> getMisSolicitudes(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(rutinasService.getMisSolicitudes(userDetails.getId()));
    }

    @PostMapping("/solicitar")
    public ResponseEntity<SolicitarRutinaResponse> solicitarRutina(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody SolicitarRutinaRequest request
    ) {
        SolicitarRutinaResponse response = rutinasService.solicitarRutina(userDetails.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
