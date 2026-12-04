package com.infiniteforce.gym.service;

import com.infiniteforce.gym.dto.EntrenadorDtos.*;
import com.infiniteforce.gym.entity.Ejercicio;
import com.infiniteforce.gym.entity.Rutina;
import com.infiniteforce.gym.entity.RutinaDetalle;
import com.infiniteforce.gym.entity.SolicitudRutina;
import com.infiniteforce.gym.entity.Usuario;
import com.infiniteforce.gym.exception.BadRequestException;
import com.infiniteforce.gym.exception.ResourceNotFoundException;
import com.infiniteforce.gym.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EntrenadorService {

    private static final DateTimeFormatter FECHA_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm");

    private final SolicitudRutinaRepository solicitudRutinaRepository;
    private final RutinaRepository rutinaRepository;
    private final RutinaDetalleRepository rutinaDetalleRepository;
    private final EjercicioRepository ejercicioRepository;
    private final UsuarioRepository usuarioRepository;
    private final MembresiaRepository membresiaRepository;

    @Transactional(readOnly = true)
    public EntrenadorDashboardResponse getDashboard() {
        YearMonth mesActual = YearMonth.now();
        LocalDateTime inicioMes = mesActual.atDay(1).atStartOfDay();
        LocalDateTime finMes = mesActual.plusMonths(1).atDay(1).atStartOfDay();

        long totalPendientes = solicitudRutinaRepository.countByEstado("Pendiente");
        long totalAprobadasMes = solicitudRutinaRepository.countAprobadasEnMes(inicioMes, finMes);
        long totalSociosActivos = membresiaRepository.countSociosActivos(LocalDate.now());

        List<SolicitudPendienteItem> pendientes = solicitudRutinaRepository
                .findPendientesWithUsuarioOrderByIdAsc()
                .stream()
                .map(sr -> {
                    Usuario u = sr.getUsuario();
                    return new SolicitudPendienteItem(
                            sr.getId(),
                            u.getId(),
                            u.getNombre(),
                            u.getEmail(),
                            u.getPeso(),
                            u.getAltura(),
                            u.getEdad(),
                            u.getGenero(),
                            sr.getObservaciones(),
                            sr.getDiasSemana(),
                            sr.getObjetivo(),
                            sr.getFechaSolicitud() != null ? sr.getFechaSolicitud().format(FECHA_FORMATTER) : ""
                    );
                })
                .toList();

        List<RutinaCatalogoItem> rutinas = rutinaRepository.findAll()
                .stream()
                .map(r -> new RutinaCatalogoItem(r.getId(), r.getNombre(), r.getTipo(), r.getFrecuencia()))
                .toList();

        return new EntrenadorDashboardResponse(
                true,
                new EntrenadorMetricas(totalPendientes, totalAprobadasMes, totalSociosActivos),
                pendientes,
                rutinas
        );
    }

    @Transactional
    public AccionEntrenadorResponse asignarRutina(AsignarRutinaRequest request) {
        SolicitudRutina solicitud = solicitudRutinaRepository.findById(request.solicitudId())
                .orElseThrow(() -> new ResourceNotFoundException("Solicitud no encontrada."));

        if (!"Pendiente".equalsIgnoreCase(solicitud.getEstado())) {
            throw new BadRequestException("Esta solicitud ya fue procesada anteriormente.");
        }

        Rutina rutina = rutinaRepository.findById(request.rutinaId())
                .orElseThrow(() -> new ResourceNotFoundException("La rutina seleccionada no existe."));

        String pautas = request.observacionesEntrenador() != null && !request.observacionesEntrenador().trim().isEmpty()
                ? request.observacionesEntrenador().trim()
                : null;

        solicitud.setEstado("Aprobada");
        solicitud.setRutina(rutina);
        solicitud.setObservacionesEntrenador(pautas);
        solicitudRutinaRepository.save(solicitud);

        Usuario socio = solicitud.getUsuario();
        socio.setRutinaActiva(rutina);
        usuarioRepository.save(socio);

        return new AccionEntrenadorResponse(
                true,
                "Plan asignado correctamente a " + socio.getNombre() + "."
        );
    }

    @Transactional
    public AccionEntrenadorResponse rechazarSolicitud(RechazarSolicitudRequest request) {
        String motivo = request.motivo() != null ? request.motivo().trim() : "";
        if (motivo.isEmpty()) {
            throw new BadRequestException("El motivo del rechazo es obligatorio.");
        }

        SolicitudRutina solicitud = solicitudRutinaRepository.findById(request.solicitudId())
                .orElseThrow(() -> new ResourceNotFoundException("Solicitud no encontrada."));

        if (!"Pendiente".equalsIgnoreCase(solicitud.getEstado())) {
            throw new BadRequestException("Esta solicitud ya fue procesada anteriormente.");
        }

        solicitud.setEstado("Rechazada");
        solicitud.setObservacionesEntrenador(motivo);
        solicitudRutinaRepository.save(solicitud);

        return new AccionEntrenadorResponse(
                true,
                "Solicitud rechazada con observaciones registradas."
        );
    }

    @Transactional(readOnly = true)
    public EntrenadorHistorialResponse getHistorial() {
        List<HistorialProcesadaItem> items = solicitudRutinaRepository
                .findHistorialProcesadas(PageRequest.of(0, 30))
                .stream()
                .map(sr -> new HistorialProcesadaItem(
                        sr.getId(),
                        sr.getUsuario().getNombre(),
                        sr.getObjetivo(),
                        sr.getRutina() != null ? sr.getRutina().getNombre() : null,
                        sr.getObservacionesEntrenador(),
                        sr.getEstado(),
                        sr.getFechaSolicitud() != null ? sr.getFechaSolicitud().format(FECHA_FORMATTER) : ""
                ))
                .toList();

        return new EntrenadorHistorialResponse(true, items);
    }

    @Transactional(readOnly = true)
    public RutinasCatalogoResponse getRutinasConDetalle() {
        List<Rutina> rutinas = rutinaRepository.findAllByOrderByIdAsc();
        List<RutinaDetalle> todosDetalles = rutinaDetalleRepository.findAllWithRutinaAndEjercicio();

        Map<Integer, List<RutinaEjercicioDetalleItem>> ejerciciosPorRutina = new LinkedHashMap<>();
        for (RutinaDetalle det : todosDetalles) {
            ejerciciosPorRutina
                    .computeIfAbsent(det.getRutina().getId(), ignored -> new ArrayList<>())
                    .add(new RutinaEjercicioDetalleItem(
                            det.getEjercicio().getId(),
                            det.getEjercicio().getNombre(),
                            det.getEjercicio().getGrupoMuscular(),
                            det.getSeries(),
                            det.getRepeticiones()
                    ));
        }

        List<RutinaConDetalleItem> items = rutinas.stream()
                .map(r -> new RutinaConDetalleItem(
                        r.getId(),
                        r.getNombre(),
                        r.getTipo(),
                        r.getFrecuencia(),
                        ejerciciosPorRutina.getOrDefault(r.getId(), List.of())
                ))
                .toList();

        return new RutinasCatalogoResponse(true, items);
    }

    @Transactional
    public CrearRutinaResponse crearRutina(CrearRutinaRequest request) {
        String nombre = request.nombre().trim();
        if (rutinaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new BadRequestException("Ya existe una plantilla de rutina con ese nombre.");
        }

        Rutina rutina = rutinaRepository.save(Rutina.builder()
                .nombre(nombre)
                .tipo(request.tipo().trim())
                .frecuencia(request.frecuencia().trim())
                .build());

        List<RutinaDetalle> detalles = new ArrayList<>();
        List<RutinaEjercicioDetalleItem> ejercicioItems = new ArrayList<>();

        for (CrearRutinaEjercicioRequest ejReq : request.ejercicios()) {
            Ejercicio ejercicio = ejercicioRepository.findById(ejReq.ejercicioId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "El ejercicio con ID " + ejReq.ejercicioId() + " no existe."
                    ));

            RutinaDetalle det = RutinaDetalle.builder()
                    .rutina(rutina)
                    .ejercicio(ejercicio)
                    .series(ejReq.series())
                    .repeticiones(ejReq.repeticiones().trim())
                    .build();
            detalles.add(det);

            ejercicioItems.add(new RutinaEjercicioDetalleItem(
                    ejercicio.getId(),
                    ejercicio.getNombre(),
                    ejercicio.getGrupoMuscular(),
                    ejReq.series(),
                    ejReq.repeticiones().trim()
            ));
        }

        rutinaDetalleRepository.saveAll(detalles);

        return new CrearRutinaResponse(
                true,
                "Plantilla \"" + rutina.getNombre() + "\" creada correctamente.",
                new RutinaConDetalleItem(
                        rutina.getId(),
                        rutina.getNombre(),
                        rutina.getTipo(),
                        rutina.getFrecuencia(),
                        ejercicioItems
                )
        );
    }

    @Transactional(readOnly = true)
    public EjerciciosListResponse getEjercicios() {
        List<EjercicioItem> items = ejercicioRepository.findAllByOrderByGrupoMuscularAscNombreAsc()
                .stream()
                .map(e -> new EjercicioItem(e.getId(), e.getNombre(), e.getGrupoMuscular()))
                .toList();
        return new EjerciciosListResponse(true, items);
    }

    @Transactional
    public CrearEjercicioResponse crearEjercicio(CrearEjercicioRequest request) {
        String nombre = request.nombre().trim();
        if (ejercicioRepository.existsByNombreIgnoreCase(nombre)) {
            throw new BadRequestException("Ya existe un ejercicio registrado con ese nombre.");
        }

        Ejercicio guardado = ejercicioRepository.save(Ejercicio.builder()
                .nombre(nombre)
                .grupoMuscular(request.grupoMuscular().trim())
                .build());

        return new CrearEjercicioResponse(
                true,
                "Ejercicio \"" + guardado.getNombre() + "\" añadido al catálogo.",
                new EjercicioItem(guardado.getId(), guardado.getNombre(), guardado.getGrupoMuscular())
        );
    }
}
