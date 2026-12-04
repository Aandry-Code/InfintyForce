package com.infiniteforce.gym.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

public final class NutricionDtos {

    private NutricionDtos() {}

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BiometriaResponse {
        private boolean success;
        private BigDecimal peso;
        private BigDecimal altura;
        private Integer edad;
        private String genero;
        private String message;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActualizarBiometriaRequest {

        @NotNull(message = "El peso es obligatorio.")
        @DecimalMin(value = "30.0", message = "El peso debe estar en un rango realista entre 30.0 kg y 250.0 kg.")
        @DecimalMax(value = "250.0", message = "El peso debe estar en un rango realista entre 30.0 kg y 250.0 kg.")
        private BigDecimal peso;

        @NotNull(message = "La altura es obligatoria.")
        @DecimalMin(value = "100.0", message = "La altura debe estar en un rango realista entre 100.0 cm y 240.0 cm.")
        @DecimalMax(value = "240.0", message = "La altura debe estar en un rango realista entre 100.0 cm y 240.0 cm.")
        private BigDecimal altura;

        @NotNull(message = "La edad es obligatoria.")
        @Min(value = 14, message = "La edad debe estar en un rango realista entre 14 y 99 años.")
        @Max(value = 99, message = "La edad debe estar en un rango realista entre 14 y 99 años.")
        private Integer edad;

        @NotBlank(message = "El género biológico es obligatorio.")
        @Pattern(
                regexp = "^(Masculino|Femenino)$",
                message = "El género biológico no es válido. Debe ser \"Masculino\" o \"Femenino\"."
        )
        private String genero;
    }
}
