package com.infiniteforce.gym.service;

import com.infiniteforce.gym.dto.AsistenciaDtos;
import com.infiniteforce.gym.entity.Asistencia;
import com.infiniteforce.gym.entity.Membresia;
import com.infiniteforce.gym.entity.Rol;
import com.infiniteforce.gym.entity.Usuario;
import com.infiniteforce.gym.exception.BadRequestException;
import com.infiniteforce.gym.exception.ForbiddenException;
import com.infiniteforce.gym.repository.AsistenciaRepository;
import com.infiniteforce.gym.repository.MembresiaRepository;
import com.infiniteforce.gym.repository.UsuarioRepository;
import com.infiniteforce.gym.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AsistenciaService {

    private static final String MSG_MEMBRESIA_INVALIDA =
            "Acceso denegado: Tu membresía se encuentra inactiva o vencida. Acércate a recepción.";
    private static final DateTimeFormatter HOUR_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FULL_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm");
    private static final List<String> MESES_ES = List.of(
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    );

    private final AsistenciaRepository asistenciaRepository;
    private final MembresiaRepository membresiaRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(noRollbackFor = ForbiddenException.class)
    public AsistenciaDtos.RegistroResponse registrarAsistencia(CustomUserDetails userDetails) {
        Integer userId = userDetails.getId();

        if (userDetails.getRol() == Rol.SOCIO) {
            Membresia membresia = membresiaRepository.findTopByUsuarioIdOrderByIdDesc(userId)
                    .orElseThrow(() -> new ForbiddenException(MSG_MEMBRESIA_INVALIDA));

            if (membresia.getFechaVencimiento() != null
                    && membresia.getFechaVencimiento().isBefore(LocalDate.now())) {
                membresia.setEstado("Vencida");
                membresiaRepository.save(membresia);
                throw new ForbiddenException(MSG_MEMBRESIA_INVALIDA);
            }

            if (!"Activa".equalsIgnoreCase(membresia.getEstado())) {
                throw new ForbiddenException(MSG_MEMBRESIA_INVALIDA);
            }
        }

        LocalDate today = LocalDate.now();
        LocalDateTime dayStart = today.atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1).minusNanos(1);

        Optional<Asistencia> existingToday = asistenciaRepository
                .findFirstByUsuarioIdAndFechaBetweenOrderByFechaAsc(userId, dayStart, dayEnd);

        if (existingToday.isPresent()) {
            String hora = HOUR_FORMATTER.format(existingToday.get().getFecha());
            throw new BadRequestException(
                    "Ya has registrado tu asistencia para el día de hoy a las " + hora + " hrs."
            );
        }

        Usuario usuario = usuarioRepository.getReferenceById(userId);
        Asistencia nueva = Asistencia.builder()
                .usuario(usuario)
                .fecha(LocalDateTime.now())
                .build();
        Asistencia saved = asistenciaRepository.save(nueva);

        long totalMes = countMonthAttendances(userId, today);

        return AsistenciaDtos.RegistroResponse.builder()
                .success(true)
                .message("Asistencia registrada correctamente en el sistema.")
                .totalAsistencias(totalMes)
                .ultimaAsistencia(FULL_FORMATTER.format(saved.getFecha()))
                .build();
    }

    @Transactional(readOnly = true)
    public AsistenciaDtos.EstadoHoyResponse getEstadoHoy(Integer userId) {
        LocalDateTime dayStart = LocalDate.now().atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1).minusNanos(1);

        Optional<Asistencia> existing = asistenciaRepository
                .findFirstByUsuarioIdAndFechaBetweenOrderByFechaAsc(userId, dayStart, dayEnd);

        return AsistenciaDtos.EstadoHoyResponse.builder()
                .asistioHoy(existing.isPresent())
                .hora(existing.map(a -> HOUR_FORMATTER.format(a.getFecha())).orElse(null))
                .build();
    }

    @Transactional(readOnly = true)
    public AsistenciaDtos.CalendarioMesResponse getCalendarioMes(Integer userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime monthStart = today.withDayOfMonth(1).atStartOfDay();
        LocalDateTime monthEnd = monthStart.plusMonths(1).minusNanos(1);

        List<Asistencia> asistencias = asistenciaRepository
                .findByUsuarioIdAndFechaBetweenOrderByFechaAsc(userId, monthStart, monthEnd);

        Map<Integer, String> uniqueDays = new LinkedHashMap<>();
        for (Asistencia a : asistencias) {
            int day = a.getFecha().getDayOfMonth();
            uniqueDays.putIfAbsent(day, HOUR_FORMATTER.format(a.getFecha()));
        }

        List<Integer> diasAsistidos = new ArrayList<>(uniqueDays.keySet());
        List<AsistenciaDtos.DiaDetalle> detalles = uniqueDays.entrySet().stream()
                .map(e -> new AsistenciaDtos.DiaDetalle(e.getKey(), e.getValue()))
                .toList();

        return AsistenciaDtos.CalendarioMesResponse.builder()
                .success(true)
                .diasAsistidos(diasAsistidos)
                .detalles(detalles)
                .mes(MESES_ES.get(today.getMonthValue() - 1))
                .anio(today.getYear())
                .total(diasAsistidos.size())
                .build();
    }

    @Transactional
    public AsistenciaDtos.ReinicioResponse reiniciarHoy(Integer userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime dayStart = today.atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1).minusNanos(1);

        asistenciaRepository.deleteByUsuarioIdAndFechaBetween(userId, dayStart, dayEnd);
        long totalMes = countMonthAttendances(userId, today);

        return AsistenciaDtos.ReinicioResponse.builder()
                .success(true)
                .message("Asistencia del día reiniciada correctamente.")
                .totalAsistencias(totalMes)
                .build();
    }

    private long countMonthAttendances(Integer userId, LocalDate refDate) {
        LocalDateTime monthStart = refDate.withDayOfMonth(1).atStartOfDay();
        LocalDateTime monthEnd = monthStart.plusMonths(1).minusNanos(1);
        return asistenciaRepository.countByUsuarioIdAndFechaBetween(userId, monthStart, monthEnd);
    }
}
