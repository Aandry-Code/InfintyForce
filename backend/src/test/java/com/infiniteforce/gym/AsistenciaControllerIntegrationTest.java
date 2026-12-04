package com.infiniteforce.gym;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.infiniteforce.gym.entity.Membresia;
import com.infiniteforce.gym.entity.Rol;
import com.infiniteforce.gym.entity.Usuario;
import com.infiniteforce.gym.repository.AsistenciaRepository;
import com.infiniteforce.gym.repository.MembresiaRepository;
import com.infiniteforce.gym.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AsistenciaControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private MembresiaRepository membresiaRepository;

    @Autowired
    private AsistenciaRepository asistenciaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Usuario socioActivo;
    private Usuario socioVencido;

    @BeforeEach
    void setUp() {
        asistenciaRepository.deleteAll();
        membresiaRepository.deleteAll();
        usuarioRepository.deleteAll();

        socioActivo = usuarioRepository.save(Usuario.builder()
                .nombre("Alex Rivera")
                .email("socio@infiniteforce.com")
                .passwordHash(passwordEncoder.encode("socio123"))
                .rol(Rol.SOCIO)
                .peso(new BigDecimal("76.50"))
                .altura(new BigDecimal("175.00"))
                .edad(26)
                .genero("Masculino")
                .build());

        membresiaRepository.save(Membresia.builder()
                .usuario(socioActivo)
                .tipo("Membresia Mensual Standard")
                .estado("Activa")
                .fechaVencimiento(LocalDate.now().plusDays(30))
                .build());

        socioVencido = usuarioRepository.save(Usuario.builder()
                .nombre("Socio Vencido")
                .email("vencido@infiniteforce.com")
                .passwordHash(passwordEncoder.encode("socio123"))
                .rol(Rol.SOCIO)
                .build());

        membresiaRepository.save(Membresia.builder()
                .usuario(socioVencido)
                .tipo("Membresia Mensual Standard")
                .estado("Activa")
                .fechaVencimiento(LocalDate.now().minusDays(2))
                .build());

        usuarioRepository.save(Usuario.builder()
                .nombre("Carlos Entrenador")
                .email("entrenador@infiniteforce.com")
                .passwordHash(passwordEncoder.encode("entrenador123"))
                .rol(Rol.ENTRENADOR)
                .build());
    }

    @Test
    void socioActivoRegistraAsistenciaConsultaCalendarioYReiniciaHoy() throws Exception {
        String token = obtenerToken("socio@infiniteforce.com", "socio123");

        // 1. Dashboard data
        mockMvc.perform(get("/api/socio/dashboard-data")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.membresia.activa").value(true))
                .andExpect(jsonPath("$.asistencias.totalMes").value(0));

        // 2. Registrar asistencia (201)
        mockMvc.perform(post("/api/asistencia")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.totalAsistencias").value(1));

        // 3. Segundo intento el mismo dia devuelve 400
        mockMvc.perform(post("/api/asistencia")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message", containsString("Ya has registrado")));

        // 4. Estado hoy y calendario del mes
        mockMvc.perform(get("/api/asistencia/estado-hoy")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.asistioHoy").value(true));

        mockMvc.perform(get("/api/asistencia/calendario-mes")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.total").value(1));

        // 5. Reiniciar asistencia de hoy
        mockMvc.perform(post("/api/asistencia/reiniciar-hoy")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.totalAsistencias").value(0));
    }

    @Test
    void socioConMembresiaVencidaRecibe403YSeActualizaEstadoAVencida() throws Exception {
        String token = obtenerToken("vencido@infiniteforce.com", "socio123");

        mockMvc.perform(post("/api/asistencia")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message", containsString("inactiva o vencida")));

        Membresia updated = membresiaRepository.findTopByUsuarioIdOrderByIdDesc(socioVencido.getId()).orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals("Vencida", updated.getEstado());
    }

    @Test
    void entrenadorPuedeRegistrarAsistenciaYConsultarDashboardConFallbackStaff() throws Exception {
        String token = obtenerToken("entrenador@infiniteforce.com", "entrenador123");

        mockMvc.perform(get("/api/socio/dashboard-data")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.membresia.tipo").value("Staff / Entrenador Oficial"))
                .andExpect(jsonPath("$.membresia.activa").value(true));

        mockMvc.perform(post("/api/asistencia")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));
    }

    private String obtenerToken(String email, String password) throws Exception {
        String payload = objectMapper.writeValueAsString(Map.of("email", email, "password", password));
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }
}
