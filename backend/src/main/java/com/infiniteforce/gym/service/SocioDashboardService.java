package com.infiniteforce.gym.service;

import com.infiniteforce.gym.dto.SocioDashboardResponse;
import com.infiniteforce.gym.entity.Asistencia;
import com.infiniteforce.gym.entity.Membresia;
import com.infiniteforce.gym.entity.Rol;
import com.infiniteforce.gym.entity.Rutina;
import com.infiniteforce.gym.entity.Usuario;
import com.infiniteforce.gym.repository.AsistenciaRepository;
import com.infiniteforce.gym.repository.MembresiaRepository;
import com.infiniteforce.gym.repository.RutinaRepository;
import com.infiniteforce.gym.repository.UsuarioRepository;
import com.infiniteforce.gym.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SocioDashboardService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm");

    private final MembresiaRepository membresiaRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final UsuarioRepository usuarioRepository;
    private final RutinaRepository rutinaRepository;

    @Transactional(readOnly = true)
    public SocioDashboardResponse getDashboardData(CustomUserDetails userDetails) {
        Integer userId = userDetails.getId();
        Rol userRol = userDetails.getRol();

        SocioDashboardResponse.MembresiaResumen membresiaResumen = buildMembresiaResumen(userId, userRol);

        LocalDate today = LocalDate.now();
        LocalDateTime monthStart = today.withDayOfMonth(1).atStartOfDay();
        LocalDateTime monthEnd = monthStart.plusMonths(1).minusNanos(1);

        long totalMes = asistenciaRepository.countByUsuarioIdAndFechaBetween(userId, monthStart, monthEnd);

        String ultimaAsistencia = asistenciaRepository.findTopByUsuarioIdOrderByFechaDesc(userId)
                .map(Asistencia::getFecha)
                .map(DATE_TIME_FORMATTER::format)
                .orElse("Sin registros en el mes");

        SocioDashboardResponse.RutinaResumen rutinaResumen = buildRutinaResumen(userId);

        return SocioDashboardResponse.builder()
                .success(true)
                .membresia(membresiaResumen)
                .asistencias(SocioDashboardResponse.AsistenciasResumen.builder()
                        .totalMes(totalMes)
                        .ultimaAsistencia(ultimaAsistencia)
                        .build())
                .rutina(rutinaResumen)
                .build();
    }

    private SocioDashboardResponse.MembresiaResumen buildMembresiaResumen(Integer userId, Rol userRol) {
        Optional<Membresia> latestOpt = membresiaRepository.findTopByUsuarioIdOrderByIdDesc(userId);

        if (latestOpt.isEmpty()) {
            if (userRol == Rol.ENTRENADOR) {
                return SocioDashboardResponse.MembresiaResumen.builder()
                        .tipo("Staff / Entrenador Oficial")
                        .estado("Activa")
                        .fechaVencimiento("Pase Permanente")
                        .activa(true)
                        .build();
            }
            return SocioDashboardResponse.MembresiaResumen.builder()
                    .tipo("Sin Membresía Activa")
                    .estado("Inactiva")
                    .fechaVencimiento("No registrada")
                    .activa(false)
                    .build();
        }

        Membresia m = latestOpt.get();
        boolean vencidaPorFecha = m.getFechaVencimiento() != null && m.getFechaVencimiento().isBefore(LocalDate.now());
        boolean activa = "Activa".equalsIgnoreCase(m.getEstado()) && !vencidaPorFecha;
        String estadoVisible = vencidaPorFecha ? "Vencida" : m.getEstado();
        String vencimientoStr = m.getFechaVencimiento() != null
                ? DATE_FORMATTER.format(m.getFechaVencimiento())
                : "No registrada";

        return SocioDashboardResponse.MembresiaResumen.builder()
                .tipo(m.getTipo())
                .estado(estadoVisible)
                .fechaVencimiento(vencimientoStr)
                .activa(activa)
                .build();
    }

    private SocioDashboardResponse.RutinaResumen buildRutinaResumen(Integer userId) {
        Rutina rutina = usuarioRepository.findByIdWithRutina(userId)
                .map(Usuario::getRutinaActiva)
                .orElse(null);

        if (rutina == null) {
            rutina = rutinaRepository.findTopByOrderByIdAsc().orElse(null);
        }

        if (rutina == null) {
            return SocioDashboardResponse.RutinaResumen.builder()
                    .id(1)
                    .nombre("Fuerza e Hipertrofia (PPL)")
                    .tipo("Hipertrofia")
                    .frecuencia("4 días por semana")
                    .build();
        }

        return SocioDashboardResponse.RutinaResumen.builder()
                .id(rutina.getId())
                .nombre(rutina.getNombre())
                .tipo(rutina.getTipo())
                .frecuencia(rutina.getFrecuencia())
                .build();
    }
}
