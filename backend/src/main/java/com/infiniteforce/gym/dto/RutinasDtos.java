package com.infiniteforce.gym.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public final class RutinasDtos {

    private RutinasDtos() {
    }

    public record RutinaInfo(
            Integer id,
            String nombre,
            String tipo,
            String frecuencia
    ) {
    }

    public record EjercicioPlanItem(
            Integer detalleId,
            Integer ejercicioId,
            String nombre,
            String grupoMuscular,
            Integer series,
            String repeticiones
    ) {
    }

    public record MiPlanResponse(
            boolean success,
            RutinaInfo rutina,
            List<EjercicioPlanItem> ejercicios
    ) {
    }

    public record SolicitudSocioItem(
            Integer id,
            String objetivo,
            Integer diasSemana,
            String observaciones,
            String observacionesEntrenador,
            String estado,
            String rutinaNombre,
            String fecha
    ) {
    }

    public record SolicitudesSocioResponse(
            boolean success,
            List<SolicitudSocioItem> solicitudes
    ) {
    }

    public record SolicitarRutinaRequest(
            @NotBlank(message = "El objetivo es obligatorio.")
            String objetivo,
            String objetivoPersonalizado,
            @NotNull(message = "Los días por semana son obligatorios.")
            @Min(value = 1, message = "Los días por semana deben estar entre 1 y 7.")
            @Max(value = 7, message = "Los días por semana deben estar entre 1 y 7.")
            Integer diasSemana,
            String observaciones
    ) {
    }

    public record SolicitarRutinaResponse(
            boolean success,
            String message,
            SolicitudSocioItem solicitud
    ) {
    }
}
