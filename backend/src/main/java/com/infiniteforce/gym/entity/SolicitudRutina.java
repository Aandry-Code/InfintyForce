package com.infiniteforce.gym.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "solicitudes_rutina")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolicitudRutina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rutina_id")
    private Rutina rutina;

    @Column(nullable = false, length = 150)
    private String objetivo;

    @Column(name = "dias_semana", nullable = false)
    private Integer diasSemana;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "observaciones_entrenador", columnDefinition = "TEXT")
    private String observacionesEntrenador;

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String estado = "Pendiente";

    @Column(name = "fecha_solicitud", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime fechaSolicitud = LocalDateTime.now();
}
