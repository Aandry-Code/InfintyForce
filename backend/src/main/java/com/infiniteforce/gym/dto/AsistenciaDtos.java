package com.infiniteforce.gym.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public final class AsistenciaDtos {

    private AsistenciaDtos() {}

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegistroResponse {
        private boolean success;
        private String message;
        private long totalAsistencias;
        private String ultimaAsistencia;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EstadoHoyResponse {
        private boolean asistioHoy;
        private String hora;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DiaDetalle {
        private int dia;
        private String hora;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CalendarioMesResponse {
        private boolean success;
        private List<Integer> diasAsistidos;
        private List<DiaDetalle> detalles;
        private String mes;
        private int anio;
        private long total;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReinicioResponse {
        private boolean success;
        private String message;
        private long totalAsistencias;
    }
}
