package com.infiniteforce.gym;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.infiniteforce.gym.entity.*;
import com.infiniteforce.gym.repository.*;
import org.junit.jupiter.api.AfterEach;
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
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RutinasAndEntrenadorIntegrationTest {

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
    private RutinaRepository rutinaRepository;

    @Autowired
    private EjercicioRepository ejercicioRepository;

    @Autowired
    private RutinaDetalleRepository rutinaDetalleRepository;

    @Autowired
    private SolicitudRutinaRepository solicitudRutinaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Rutina rutinaBase;
    private Rutina rutinaAvanzada;

    @BeforeEach
    void setUp() {
        cleanDatabase();

        rutinaBase = rutinaRepository.save(Rutina.builder()
                .nombre("Full Body Inicial")
                .tipo("Acondicionamiento")
                .frecuencia("3 días por semana")
                .build());

        rutinaAvanzada = rutinaRepository.save(Rutina.builder()
                .nombre("Fuerza e Hipertrofia (PPL)")
                .tipo("Hipertrofia")
                .frecuencia("5 días por semana")
                .build());

        Ejercicio pressBanca = ejercicioRepository.save(Ejercicio.builder()
                .nombre("Press de Banca Plano")
                .grupoMuscular("Pecho")
                .build());

        Ejercicio sentadilla = ejercicioRepository.save(Ejercicio.builder()
                .nombre("Sentadilla Libre")
                .grupoMuscular("Piernas")
                .build());

        rutinaDetalleRepository.save(RutinaDetalle.builder()
                .rutina(rutinaBase)
                .ejercicio(pressBanca)
                .series(3)
                .repeticiones("12")
                .build());

        rutinaDetalleRepository.save(RutinaDetalle.builder()
                .rutina(rutinaAvanzada)
                .ejercicio(sentadilla)
                .series(4)
                .repeticiones("8-10")
                .build());

        Usuario socio = usuarioRepository.save(Usuario.builder()
                .nombre("Alex Rivera")
                .email("socio@infiniteforce.com")
                .passwordHash(passwordEncoder.encode("socio123"))
                .rol(Rol.SOCIO)
                .peso(new BigDecimal("76.50"))
                .altura(new BigDecimal("175.00"))
                .edad(26)
                .genero("Masculino")
                .rutinaActiva(rutinaBase)
                .build());

        membresiaRepository.save(Membresia.builder()
                .usuario(socio)
                .tipo("Mensual Standard")
                .estado("Activa")
                .fechaVencimiento(LocalDate.now().plusDays(25))
                .build());

        usuarioRepository.save(Usuario.builder()
                .nombre("Carlos Mendoza")
                .email("entrenador@infiniteforce.com")
                .passwordHash(passwordEncoder.encode("entrenador123"))
                .rol(Rol.ENTRENADOR)
                .peso(new BigDecimal("82.00"))
                .altura(new BigDecimal("178.00"))
                .edad(31)
                .genero("Masculino")
                .build());
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }

    private void cleanDatabase() {
        solicitudRutinaRepository.deleteAll();
        asistenciaRepository.deleteAll();
        membresiaRepository.deleteAll();
        usuarioRepository.deleteAll();
        rutinaDetalleRepository.deleteAll();
        rutinaRepository.deleteAll();
        ejercicioRepository.deleteAll();
    }

    @Test
    void socioCannotSubmitDuplicatePendingSolicitud() throws Exception {
        String socioToken = loginAndGetToken("socio@infiniteforce.com", "socio123");

        mockMvc.perform(post("/api/rutinas/solicitar")
                        .header("Authorization", "Bearer " + socioToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "objetivo", "Hipertrofia Muscular",
                                "diasSemana", 5,
                                "observaciones", "Sin lesiones previas"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.solicitud.estado").value("Pendiente"));

        mockMvc.perform(post("/api/rutinas/solicitar")
                        .header("Authorization", "Bearer " + socioToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "objetivo", "Otro",
                                "objetivoPersonalizado", "Resistencia",
                                "diasSemana", 4
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Ya tienes una solicitud de rutina en estado Pendiente")));
    }

    @Test
    void socioIsForbiddenFromEntrenadorEndpoints() throws Exception {
        String socioToken = loginAndGetToken("socio@infiniteforce.com", "socio123");

        mockMvc.perform(get("/api/entrenador/dashboard")
                        .header("Authorization", "Bearer " + socioToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void fullWorkflowSocioSolicitaEntrenadorApruebaYSocioVeNuevoPlan() throws Exception {
        String socioToken = loginAndGetToken("socio@infiniteforce.com", "socio123");
        String entrenadorToken = loginAndGetToken("entrenador@infiniteforce.com", "entrenador123");

        // 1. Socio solicita rutina con objetivo personalizado ("Otro")
        MvcResult solResult = mockMvc.perform(post("/api/rutinas/solicitar")
                        .header("Authorization", "Bearer " + socioToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "objetivo", "Otro",
                                "objetivoPersonalizado", "Recomposición Corporal Avanzada",
                                "diasSemana", 5,
                                "observaciones", "Molestia leve en hombro derecho"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitud.objetivo").value("Recomposición Corporal Avanzada"))
                .andReturn();

        int solicitudId = objectMapper.readTree(solResult.getResponse().getContentAsString())
                .get("solicitud").get("id").asInt();

        // 2. Entrenador consulta dashboard y ve la solicitud pendiente + biometría
        mockMvc.perform(get("/api/entrenador/dashboard")
                        .header("Authorization", "Bearer " + entrenadorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.metricas.totalPendientes").value(1))
                .andExpect(jsonPath("$.metricas.totalSociosActivos").value(1))
                .andExpect(jsonPath("$.pendientes", hasSize(1)))
                .andExpect(jsonPath("$.pendientes[0].socioNombre").value("Alex Rivera"))
                .andExpect(jsonPath("$.pendientes[0].lesiones").value("Molestia leve en hombro derecho"))
                .andExpect(jsonPath("$.rutinas", hasSize(2)));

        // 3. Entrenador asigna la rutina avanzada
        mockMvc.perform(post("/api/entrenador/solicitudes/asignar")
                        .header("Authorization", "Bearer " + entrenadorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "solicitudId", solicitudId,
                                "rutinaId", rutinaAvanzada.getId(),
                                "observacionesEntrenador", "Calentar manguito rotador antes de cada sesión"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 4. Socio ve su nuevo plan asignado con ejercicios
        mockMvc.perform(get("/api/rutinas/mi-plan")
                        .header("Authorization", "Bearer " + socioToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rutina.id").value(rutinaAvanzada.getId()))
                .andExpect(jsonPath("$.rutina.nombre").value("Fuerza e Hipertrofia (PPL)"))
                .andExpect(jsonPath("$.ejercicios", hasSize(1)))
                .andExpect(jsonPath("$.ejercicios[0].nombre").value("Sentadilla Libre"));

        // 5. Socio ve su historial actualizado con observaciones del entrenador
        mockMvc.perform(get("/api/rutinas/solicitudes")
                        .header("Authorization", "Bearer " + socioToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.solicitudes[0].estado").value("Aprobada"))
                .andExpect(jsonPath("$.solicitudes[0].rutinaNombre").value("Fuerza e Hipertrofia (PPL)"))
                .andExpect(jsonPath("$.solicitudes[0].observacionesEntrenador").value("Calentar manguito rotador antes de cada sesión"));

        // 6. Entrenador ve historial procesado
        mockMvc.perform(get("/api/entrenador/solicitudes/historial")
                        .header("Authorization", "Bearer " + entrenadorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.historial", hasSize(1)))
                .andExpect(jsonPath("$.historial[0].estado").value("Aprobada"));
    }

    @Test
    void entrenadorRejectRequiresMotivoAndUpdatesHistorial() throws Exception {
        String socioToken = loginAndGetToken("socio@infiniteforce.com", "socio123");
        String entrenadorToken = loginAndGetToken("entrenador@infiniteforce.com", "entrenador123");

        MvcResult solResult = mockMvc.perform(post("/api/rutinas/solicitar")
                        .header("Authorization", "Bearer " + socioToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "objetivo", "Fuerza Máxima",
                                "diasSemana", 6
                        ))))
                .andExpect(status().isCreated())
                .andReturn();

        int solicitudId = objectMapper.readTree(solResult.getResponse().getContentAsString())
                .get("solicitud").get("id").asInt();

        // Motivo vacío -> 400
        mockMvc.perform(post("/api/entrenador/solicitudes/rechazar")
                        .header("Authorization", "Bearer " + entrenadorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "solicitudId", solicitudId,
                                "motivo", "   "
                        ))))
                .andExpect(status().isBadRequest());

        // Motivo válido -> 200
        mockMvc.perform(post("/api/entrenador/solicitudes/rechazar")
                        .header("Authorization", "Bearer " + entrenadorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "solicitudId", solicitudId,
                                "motivo", "Actualiza primero tu peso y estatura en Nutrición."
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/api/entrenador/solicitudes/historial")
                        .header("Authorization", "Bearer " + entrenadorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.historial[0].estado").value("Rechazada"))
                .andExpect(jsonPath("$.historial[0].observacionesEntrenador").value("Actualiza primero tu peso y estatura en Nutrición."));
    }

    @Test
    void entrenadorCanListAndCreateRutinasAndEjerciciosWithValidation() throws Exception {
        String entrenadorToken = loginAndGetToken("entrenador@infiniteforce.com", "entrenador123");

        // 1. Listar rutinas con detalle de ejercicios
        mockMvc.perform(get("/api/entrenador/rutinas")
                        .header("Authorization", "Bearer " + entrenadorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rutinas", hasSize(2)))
                .andExpect(jsonPath("$.rutinas[0].ejercicios", hasSize(1)));

        // 2. Crear ejercicio nuevo y obtener su ID
        MvcResult ejRes = mockMvc.perform(post("/api/entrenador/ejercicios")
                        .header("Authorization", "Bearer " + entrenadorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "nombre", "Face Pull en Polea",
                                "grupoMuscular", "Deltoides"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ejercicio.nombre").value("Face Pull en Polea"))
                .andReturn();

        int nuevoEjId = objectMapper.readTree(ejRes.getResponse().getContentAsString())
                .get("ejercicio").get("id").asInt();

        // 3. Validación: crear rutina sin ejercicios -> 400
        mockMvc.perform(post("/api/entrenador/rutinas")
                        .header("Authorization", "Bearer " + entrenadorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "nombre", "Rutina Inválida",
                                "tipo", "Fuerza",
                                "frecuencia", "3 días por semana",
                                "ejercicios", List.of()
                        ))))
                .andExpect(status().isBadRequest());

        // 4. Creación válida de plantilla -> 201
        mockMvc.perform(post("/api/entrenador/rutinas")
                        .header("Authorization", "Bearer " + entrenadorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "nombre", "Hombro y Salud Escapular",
                                "tipo", "Rehabilitación",
                                "frecuencia", "3 días por semana",
                                "ejercicios", List.of(Map.of(
                                        "ejercicioId", nuevoEjId,
                                        "series", 3,
                                        "repeticiones", "15 reps"
                                ))
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rutina.nombre").value("Hombro y Salud Escapular"))
                .andExpect(jsonPath("$.rutina.ejercicios", hasSize(1)));

        // 5. Verificar en catálogo actualizado
        mockMvc.perform(get("/api/entrenador/rutinas")
                        .header("Authorization", "Bearer " + entrenadorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rutinas", hasSize(3)));
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }
}
