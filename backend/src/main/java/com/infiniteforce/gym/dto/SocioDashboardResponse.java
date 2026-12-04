package com.infiniteforce.gym.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocioDashboardResponse {
    private boolean success;
    private MembresiaResumen membresia;
    private AsistenciasResumen asistencias;
    private RutinaResumen rutina;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MembresiaResumen {
        private String tipo;
        private String estado;
        private String fechaVencimiento;
        private boolean activa;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AsistenciasResumen {
        private long totalMes;
        private String ultimaAsistencia;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RutinaResumen {
        private Integer id;
        private String nombre;
        private String tipo;
        private String frecuencia;
    }
}
