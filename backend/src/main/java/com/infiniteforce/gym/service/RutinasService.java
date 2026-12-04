package com.infiniteforce.gym.service;

import com.infiniteforce.gym.dto.RutinasDtos.*;
import com.infiniteforce.gym.entity.Rutina;
import com.infiniteforce.gym.entity.SolicitudRutina;
import com.infiniteforce.gym.entity.Usuario;
import com.infiniteforce.gym.exception.BadRequestException;
import com.infiniteforce.gym.exception.ResourceNotFoundException;
import com.infiniteforce.gym.repository.RutinaDetalleRepository;
import com.infiniteforce.gym.repository.RutinaRepository;
import com.infiniteforce.gym.repository.SolicitudRutinaRepository;
import com.infiniteforce.gym.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RutinasService {

    private static final DateTimeFormatter FECHA_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm");

    private final UsuarioRepository usuarioRepository;
    private final RutinaRepository rutinaRepository;
    private final RutinaDetalleRepository rutinaDetalleRepository;
    private final SolicitudRutinaRepository solicitudRutinaRepository;

    @Transactional(readOnly = true)
    public MiPlanResponse getMiPlan(Integer usuarioId) {
        Usuario usuario = usuarioRepository.findByIdWithRutina(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));

        Rutina rutina = usuario.getRutinaActiva();
        if (rutina == null) {
            rutina = rutinaRepository.findById(1)
                    .or(() -> rutinaRepository.findTopByOrderByIdAsc())
                    .orElse(null);
        }

        if (rutina == null) {
            return new MiPlanResponse(true, null, List.of());
        }

        List<EjercicioPlanItem> ejercicios = rutinaDetalleRepository.findByRutinaIdWithEjercicio(rutina.getId())
                .stream()
                .map(det -> new EjercicioPlanItem(
                        det.getId(),
                        det.getEjercicio().getId(),
                        det.getEjercicio().getNombre(),
                        det.getEjercicio().getGrupoMuscular(),
                        det.getSeries(),
                        det.getRepeticiones()
                ))
                .toList();

        return new MiPlanResponse(
                true,
                new RutinaInfo(rutina.getId(), rutina.getNombre(), rutina.getTipo(), rutina.getFrecuencia()),
                ejercicios
        );
    }

    @Transactional(readOnly = true)
    public SolicitudesSocioResponse getMisSolicitudes(Integer usuarioId) {
        List<SolicitudSocioItem> items = solicitudRutinaRepository
                .findByUsuarioIdWithRutinaOrderByIdDesc(usuarioId)
                .stream()
                .map(this::toSolicitudSocioItem)
                .toList();
        return new SolicitudesSocioResponse(true, items);
    }

    @Transactional
    public SolicitarRutinaResponse solicitarRutina(Integer usuarioId, SolicitarRutinaRequest request) {
        if (solicitudRutinaRepository.existsByUsuarioIdAndEstado(usuarioId, "Pendiente")) {
            throw new BadRequestException(
                    "Ya tienes una solicitud de rutina en estado Pendiente. Espera la evaluación del entrenador antes de enviar una nueva."
            );
        }

        String objetivoFinal = resolveObjetivo(request);
        if (request.diasSemana() == null || request.diasSemana() < 1 || request.diasSemana() > 7) {
            throw new BadRequestException("Los días por semana deben estar entre 1 y 7.");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));

        String observacionesLimpia = request.observaciones() != null && !request.observaciones().trim().isEmpty()
                ? request.observaciones().trim()
                : null;

        SolicitudRutina nueva = SolicitudRutina.builder()
                .usuario(usuario)
                .objetivo(objetivoFinal)
                .diasSemana(request.diasSemana())
                .observaciones(observacionesLimpia)
                .estado("Pendiente")
                .fechaSolicitud(LocalDateTime.now())
                .build();

        SolicitudRutina guardada = solicitudRutinaRepository.save(nueva);

        return new SolicitarRutinaResponse(
                true,
                "Solicitud de rutina enviada correctamente. Un entrenador evaluará tu perfil pronto.",
                toSolicitudSocioItem(guardada)
        );
    }

    private String resolveObjetivo(SolicitarRutinaRequest request) {
        String raw = request.objetivo() != null ? request.objetivo().trim() : "";
        String finalObjetivo = "Otro".equalsIgnoreCase(raw)
                ? (request.objetivoPersonalizado() != null ? request.objetivoPersonalizado().trim() : "")
                : raw;

        if (finalObjetivo.length() < 3 || finalObjetivo.length() > 150) {
            throw new BadRequestException("El objetivo debe tener entre 3 y 150 caracteres.");
        }
        return finalObjetivo;
    }

    private SolicitudSocioItem toSolicitudSocioItem(SolicitudRutina sr) {
        String rutinaNombre = sr.getRutina() != null ? sr.getRutina().getNombre() : null;
        String fecha = sr.getFechaSolicitud() != null ? sr.getFechaSolicitud().format(FECHA_FORMATTER) : "";
        return new SolicitudSocioItem(
                sr.getId(),
                sr.getObjetivo(),
                sr.getDiasSemana(),
                sr.getObservaciones(),
                sr.getObservacionesEntrenador(),
                sr.getEstado(),
                rutinaNombre,
                fecha
        );
    }
}
