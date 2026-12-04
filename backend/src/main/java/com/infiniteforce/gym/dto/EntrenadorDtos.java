package com.infiniteforce.gym.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public final class EntrenadorDtos {

    private EntrenadorDtos() {
    }

    public record EntrenadorMetricas(
            long totalPendientes,
            long totalAprobadasMes,
            long totalSociosActivos
    ) {
    }

    public record SolicitudPendienteItem(
            Integer id,
            Integer socioId,
            String socioNombre,
            String socioEmail,
            BigDecimal peso,
            BigDecimal altura,
            Integer edad,
            String genero,
            String lesiones,
            Integer diasSemana,
            String objetivo,
            String fechaSolicitud
    ) {
    }

    public record RutinaCatalogoItem(
            Integer id,
            String nombre,
            String tipo,
            String frecuencia
    ) {
    }

    public record EntrenadorDashboardResponse(
            boolean success,
            EntrenadorMetricas metricas,
            List<SolicitudPendienteItem> pendientes,
            List<RutinaCatalogoItem> rutinas
    ) {
    }

    public record AsignarRutinaRequest(
            @NotNull(message = "El ID de la solicitud es obligatorio.")
            Integer solicitudId,
            @NotNull(message = "Debes seleccionar una rutina del catálogo.")
            Integer rutinaId,
            String observacionesEntrenador
    ) {
    }

    public record RechazarSolicitudRequest(
            @NotNull(message = "El ID de la solicitud es obligatorio.")
            Integer solicitudId,
            @NotBlank(message = "El motivo del rechazo es obligatorio.")
            String motivo
    ) {
    }

    public record HistorialProcesadaItem(
            Integer id,
            String socioNombre,
            String objetivo,
            String rutinaNombre,
            String observacionesEntrenador,
            String estado,
            String fecha
    ) {
    }

    public record EntrenadorHistorialResponse(
            boolean success,
            List<HistorialProcesadaItem> historial
    ) {
    }

    public record AccionEntrenadorResponse(
            boolean success,
            String message
    ) {
    }

    public record RutinaEjercicioDetalleItem(
            Integer ejercicioId,
            String nombre,
            String grupoMuscular,
            Integer series,
            String repeticiones
    ) {
    }

    public record RutinaConDetalleItem(
            Integer id,
            String nombre,
            String tipo,
            String frecuencia,
            List<RutinaEjercicioDetalleItem> ejercicios
    ) {
    }

    public record RutinasCatalogoResponse(
            boolean success,
            List<RutinaConDetalleItem> rutinas
    ) {
    }

    public record CrearRutinaEjercicioRequest(
            @NotNull(message = "El ID del ejercicio es obligatorio.")
            Integer ejercicioId,
            @NotNull(message = "Las series son obligatorias.")
            @Min(value = 1, message = "Las series deben ser al menos 1.")
            Integer series,
            @NotBlank(message = "Las repeticiones son obligatorias.")
            String repeticiones
    ) {
    }

    public record CrearRutinaRequest(
            @NotBlank(message = "El nombre de la rutina es obligatorio.")
            String nombre,
            @NotBlank(message = "El tipo/enfoque es obligatorio.")
            String tipo,
            @NotBlank(message = "La frecuencia es obligatoria.")
            String frecuencia,
            @NotEmpty(message = "Debes incluir al menos un ejercicio en la rutina.")
            @Valid
            List<CrearRutinaEjercicioRequest> ejercicios
    ) {
    }

    public record CrearRutinaResponse(
            boolean success,
            String message,
            RutinaConDetalleItem rutina
    ) {
    }

    public record EjercicioItem(
            Integer id,
            String nombre,
            String grupoMuscular
    ) {
    }

    public record EjerciciosListResponse(
            boolean success,
            List<EjercicioItem> ejercicios
    ) {
    }

    public record CrearEjercicioRequest(
            @NotBlank(message = "El nombre del ejercicio es obligatorio.")
            String nombre,
            @NotBlank(message = "El grupo muscular es obligatorio.")
            String grupoMuscular
    ) {
    }

    public record CrearEjercicioResponse(
            boolean success,
            String message,
            EjercicioItem ejercicio
    ) {
    }
}
