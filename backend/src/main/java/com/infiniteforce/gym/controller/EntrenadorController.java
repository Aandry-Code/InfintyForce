package com.infiniteforce.gym.controller;

import com.infiniteforce.gym.dto.EntrenadorDtos.*;
import com.infiniteforce.gym.service.EntrenadorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/entrenador")
@RequiredArgsConstructor
public class EntrenadorController {

    private final EntrenadorService entrenadorService;

    @GetMapping("/dashboard")
    public ResponseEntity<EntrenadorDashboardResponse> getDashboard() {
        return ResponseEntity.ok(entrenadorService.getDashboard());
    }

    @PostMapping("/solicitudes/asignar")
    public ResponseEntity<AccionEntrenadorResponse> asignarRutina(
            @Valid @RequestBody AsignarRutinaRequest request
    ) {
        return ResponseEntity.ok(entrenadorService.asignarRutina(request));
    }

    @PostMapping("/solicitudes/rechazar")
    public ResponseEntity<AccionEntrenadorResponse> rechazarSolicitud(
            @Valid @RequestBody RechazarSolicitudRequest request
    ) {
        return ResponseEntity.ok(entrenadorService.rechazarSolicitud(request));
    }

    @GetMapping("/solicitudes/historial")
    public ResponseEntity<EntrenadorHistorialResponse> getHistorial() {
        return ResponseEntity.ok(entrenadorService.getHistorial());
    }

    @GetMapping("/rutinas")
    public ResponseEntity<RutinasCatalogoResponse> getRutinas() {
        return ResponseEntity.ok(entrenadorService.getRutinasConDetalle());
    }

    @PostMapping("/rutinas")
    public ResponseEntity<CrearRutinaResponse> crearRutina(
            @Valid @RequestBody CrearRutinaRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(entrenadorService.crearRutina(request));
    }

    @GetMapping("/ejercicios")
    public ResponseEntity<EjerciciosListResponse> getEjercicios() {
        return ResponseEntity.ok(entrenadorService.getEjercicios());
    }

    @PostMapping("/ejercicios")
    public ResponseEntity<CrearEjercicioResponse> crearEjercicio(
            @Valid @RequestBody CrearEjercicioRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(entrenadorService.crearEjercicio(request));
    }
}
