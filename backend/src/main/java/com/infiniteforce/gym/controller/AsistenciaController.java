package com.infiniteforce.gym.controller;

import com.infiniteforce.gym.dto.AsistenciaDtos;
import com.infiniteforce.gym.security.CustomUserDetails;
import com.infiniteforce.gym.service.AsistenciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/asistencia")
@RequiredArgsConstructor
public class AsistenciaController {

    private final AsistenciaService asistenciaService;

    @PostMapping
    public ResponseEntity<AsistenciaDtos.RegistroResponse> registrarAsistencia(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        AsistenciaDtos.RegistroResponse response = asistenciaService.registrarAsistencia(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/estado-hoy")
    public ResponseEntity<AsistenciaDtos.EstadoHoyResponse> getEstadoHoy(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(asistenciaService.getEstadoHoy(userDetails.getId()));
    }

    @GetMapping("/calendario-mes")
    public ResponseEntity<AsistenciaDtos.CalendarioMesResponse> getCalendarioMes(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(asistenciaService.getCalendarioMes(userDetails.getId()));
    }

    @PostMapping("/reiniciar-hoy")
    public ResponseEntity<AsistenciaDtos.ReinicioResponse> reiniciarHoy(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(asistenciaService.reiniciarHoy(userDetails.getId()));
    }
}
