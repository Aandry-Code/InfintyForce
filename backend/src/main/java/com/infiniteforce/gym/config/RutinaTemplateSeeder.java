package com.infiniteforce.gym.config;

import com.infiniteforce.gym.entity.Ejercicio;
import com.infiniteforce.gym.entity.Rutina;
import com.infiniteforce.gym.entity.RutinaDetalle;
import com.infiniteforce.gym.repository.EjercicioRepository;
import com.infiniteforce.gym.repository.RutinaDetalleRepository;
import com.infiniteforce.gym.repository.RutinaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class RutinaTemplateSeeder implements CommandLineRunner {

    private final EjercicioRepository ejercicioRepository;
    private final RutinaRepository rutinaRepository;
    private final RutinaDetalleRepository rutinaDetalleRepository;

    @Override
    @Transactional
    public void run(String... args) {
        Map<String, Ejercicio> catalogo = ensureEjercicios();

        ensureTemplate(
                "Fuerza e Hipertrofia (PPL)",
                "Hipertrofia",
                "4 días por semana",
                List.of(
                        new DetalleSeed("Press de Banca Plano con Barra", 4, "8 - 10 reps"),
                        new DetalleSeed("Sentadilla Trasera con Barra", 4, "6 - 8 reps"),
                        new DetalleSeed("Peso Muerto Rumano", 3, "10 - 12 reps"),
                        new DetalleSeed("Press Militar con Mancuernas", 4, "10 - 12 reps"),
                        new DetalleSeed("Dominadas Pronas con Lastre", 3, "Al fallo")
                ),
                catalogo
        );

        ensureTemplate(
                "Full Body — Acondicionamiento General",
                "Mantenimiento",
                "3 días por semana",
                List.of(
                        new DetalleSeed("Prensa Inclinada de Piernas", 3, "12 reps"),
                        new DetalleSeed("Press Inclinado con Mancuernas", 3, "10 - 12 reps"),
                        new DetalleSeed("Remo en Polea Baja", 3, "12 reps"),
                        new DetalleSeed("Elevaciones Laterales con Mancuernas", 3, "15 reps"),
                        new DetalleSeed("Plancha Abdominal Isométrica", 3, "45 seg")
                ),
                catalogo
        );

        ensureTemplate(
                "Torso / Pierna — Fuerza Base",
                "Fuerza",
                "4 días por semana",
                List.of(
                        new DetalleSeed("Press de Banca Plano con Barra", 4, "5 - 6 reps"),
                        new DetalleSeed("Remo con Barra Pendlay", 4, "6 - 8 reps"),
                        new DetalleSeed("Sentadilla Trasera con Barra", 4, "5 - 6 reps"),
                        new DetalleSeed("Peso Muerto Rumano", 4, "6 - 8 reps"),
                        new DetalleSeed("Curl de Bíceps con Barra Z", 3, "8 - 10 reps"),
                        new DetalleSeed("Extensión de Tríceps en Polea", 3, "10 - 12 reps")
                ),
                catalogo
        );

        ensureTemplate(
                "Definición & Circuito Metabólico",
                "Definición",
                "5 días por semana",
                List.of(
                        new DetalleSeed("Zancadas Dinámicas con Mancuernas", 4, "14 por pierna"),
                        new DetalleSeed("Press Inclinado con Mancuernas", 4, "15 reps"),
                        new DetalleSeed("Jalón al Pecho en Polea", 4, "15 reps"),
                        new DetalleSeed("Elevaciones Laterales con Mancuernas", 3, "15 - 20 reps"),
                        new DetalleSeed("Plancha Abdominal Isométrica", 4, "60 seg"),
                        new DetalleSeed("Sprints en Cinta / Remo Ergómetro", 4, "3 min activos")
                ),
                catalogo
        );

        ensureTemplate(
                "Bajo Impacto / Movilidad y Lesiones",
                "Rehabilitación",
                "3 días por semana",
                List.of(
                        new DetalleSeed("Prensa Inclinada de Piernas", 3, "12 - 15 reps suaves"),
                        new DetalleSeed("Curl Femoral Tumbado en Máquina", 3, "12 - 15 reps"),
                        new DetalleSeed("Remo en Polea Baja", 3, "12 reps controladas"),
                        new DetalleSeed("Face Pull en Polea Alta", 3, "15 reps"),
                        new DetalleSeed("Plancha Abdominal Isométrica", 3, "30 seg")
                ),
                catalogo
        );
    }

    private Map<String, Ejercicio> ensureEjercicios() {
        List<EjercicioSeed> seeds = List.of(
                new EjercicioSeed("Press de Banca Plano con Barra", "Pectoral"),
                new EjercicioSeed("Press Inclinado con Mancuernas", "Pectoral"),
                new EjercicioSeed("Dominadas Pronas con Lastre", "Dorsal"),
                new EjercicioSeed("Remo en Polea Baja", "Dorsal"),
                new EjercicioSeed("Remo con Barra Pendlay", "Dorsal"),
                new EjercicioSeed("Jalón al Pecho en Polea", "Dorsal"),
                new EjercicioSeed("Sentadilla Trasera con Barra", "Cuádriceps"),
                new EjercicioSeed("Prensa Inclinada de Piernas", "Cuádriceps"),
                new EjercicioSeed("Zancadas Dinámicas con Mancuernas", "Cuádriceps"),
                new EjercicioSeed("Peso Muerto Rumano", "Isquiosurales"),
                new EjercicioSeed("Curl Femoral Tumbado en Máquina", "Isquiosurales"),
                new EjercicioSeed("Press Militar con Mancuernas", "Deltoides"),
                new EjercicioSeed("Elevaciones Laterales con Mancuernas", "Deltoides"),
                new EjercicioSeed("Face Pull en Polea Alta", "Deltoides"),
                new EjercicioSeed("Curl de Bíceps con Barra Z", "Brazos"),
                new EjercicioSeed("Extensión de Tríceps en Polea", "Brazos"),
                new EjercicioSeed("Plancha Abdominal Isométrica", "Core"),
                new EjercicioSeed("Sprints en Cinta / Remo Ergómetro", "Cardio")
        );

        Map<String, Ejercicio> map = new LinkedHashMap<>();
        for (EjercicioSeed s : seeds) {
            Ejercicio ej = ejercicioRepository.findByNombreIgnoreCase(s.nombre())
                    .orElseGet(() -> ejercicioRepository.save(Ejercicio.builder()
                            .nombre(s.nombre())
                            .grupoMuscular(s.grupoMuscular())
                            .build()));
            map.put(s.nombre(), ej);
        }
        return map;
    }

    private void ensureTemplate(
            String nombre,
            String tipo,
            String frecuencia,
            List<DetalleSeed> detalles,
            Map<String, Ejercicio> catalogo
    ) {
        if (rutinaRepository.existsByNombreIgnoreCase(nombre)) {
            return;
        }

        Rutina rutina = rutinaRepository.save(Rutina.builder()
                .nombre(nombre)
                .tipo(tipo)
                .frecuencia(frecuencia)
                .build());

        List<RutinaDetalle> items = detalles.stream()
                .map(d -> RutinaDetalle.builder()
                        .rutina(rutina)
                        .ejercicio(catalogo.get(d.ejercicioNombre()))
                        .series(d.series())
                        .repeticiones(d.repeticiones())
                        .build())
                .toList();

        rutinaDetalleRepository.saveAll(items);
        log.info("Plantilla de rutina sembrada: {}", nombre);
    }

    private record EjercicioSeed(String nombre, String grupoMuscular) {
    }

    private record DetalleSeed(String ejercicioNombre, int series, String repeticiones) {
    }
}
