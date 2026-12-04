package com.infiniteforce.gym;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthAndRbacIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AsistenciaRepository asistenciaRepository;

    @Autowired
    private MembresiaRepository membresiaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        asistenciaRepository.deleteAll();
        membresiaRepository.deleteAll();
        usuarioRepository.deleteAll();

        usuarioRepository.save(Usuario.builder()
                .nombre("Administrador General")
                .email("admin@infiniteforce.com")
                .passwordHash(passwordEncoder.encode("admin123"))
                .rol(Rol.ADMIN)
                .peso(new BigDecimal("80.00"))
                .altura(new BigDecimal("180.00"))
                .edad(32)
                .genero("Masculino")
                .build());

        usuarioRepository.save(Usuario.builder()
                .nombre("Carlos Entrenador")
                .email("entrenador@infiniteforce.com")
                .passwordHash(passwordEncoder.encode("entrenador123"))
                .rol(Rol.ENTRENADOR)
                .peso(new BigDecimal("85.50"))
                .altura(new BigDecimal("182.00"))
                .edad(29)
                .genero("Masculino")
                .build());

        // Simula hash $2b$10$ generado originalmente por Node bcrypt para "socio123"
        usuarioRepository.save(Usuario.builder()
                .nombre("Alex Rivera")
                .email("socio@infiniteforce.com")
                .passwordHash(passwordEncoder.encode("socio123").replaceFirst("^\\$2a\\$", "\\$2b\\$"))
                .rol(Rol.SOCIO)
                .peso(new BigDecimal("76.50"))
                .altura(new BigDecimal("175.00"))
                .edad(26)
                .genero("Masculino")
                .build());
    }

    @Test
    void healthEndpointEsPublicoYConfirmaConexion() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.database").value("CONNECTED"));
    }

    @Test
    void corsPermiteOrigenAngularLocalhost4200() throws Exception {
        mockMvc.perform(options("/api/auth/login")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    @Test
    void loginExitosoDevuelveJwtYDatosDeUsuarioIncluyendoHash2b() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "email", "  SOCIO@InfiniteForce.com ",
                "password", "socio123"
        ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value("socio@infiniteforce.com"))
                .andExpect(jsonPath("$.user.rol").value("socio"));
    }

    @Test
    void loginFallidoDevuelve401ConMensajeGenericoParaUsuarioInexistenteYClaveIncorrecta() throws Exception {
        String badEmailUser = objectMapper.writeValueAsString(Map.of(
                "email", "noexiste@infiniteforce.com",
                "password", "cualquiera123"
        ));

        MvcResult resNoUser = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badEmailUser))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Credenciales inválidas. Verifique los datos ingresados."))
                .andReturn();

        String badPassword = objectMapper.writeValueAsString(Map.of(
                "email", "admin@infiniteforce.com",
                "password", "claveIncorrecta"
        ));

        MvcResult resWrongPass = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badPassword))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Credenciales inválidas. Verifique los datos ingresados."))
                .andReturn();

        String msg1 = objectMapper.readTree(resNoUser.getResponse().getContentAsString()).get("message").asText();
        String msg2 = objectMapper.readTree(resWrongPass.getResponse().getContentAsString()).get("message").asText();
        org.junit.jupiter.api.Assertions.assertEquals(msg1, msg2);
    }

    @Test
    void loginPayloadInvalidoDevuelve400ConErroresDeValidacion() throws Exception {
        String invalidEmailBody = objectMapper.writeValueAsString(Map.of(
                "email", "correo-invalido",
                "password", "   "
        ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidEmailBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void authMeSinTokenDevuelve401YConJwtValidoDevuelve200() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        String token = obtenerToken("admin@infiniteforce.com", "admin123");

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.user.email").value("admin@infiniteforce.com"))
                .andExpect(jsonPath("$.user.rol").value("admin"));
    }

    @Test
    void controlDeAccesoPorRolesSocioRecibe403EnAdminYEntrenadorAccedeASocio() throws Exception {
        String socioToken = obtenerToken("socio@infiniteforce.com", "socio123");
        String entrenadorToken = obtenerToken("entrenador@infiniteforce.com", "entrenador123");
        String adminToken = obtenerToken("admin@infiniteforce.com", "admin123");

        // Socio accede a /api/socio/status (200) pero es bloqueado en /api/admin/status (403)
        mockMvc.perform(get("/api/socio/status")
                        .header("Authorization", "Bearer " + socioToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.module").value("socio"));

        mockMvc.perform(get("/api/admin/status")
                        .header("Authorization", "Bearer " + socioToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));

        // Entrenador hereda permisos de Socio via RoleHierarchy (200 en /api/socio/status), pero recibe 403 en /api/admin/status
        mockMvc.perform(get("/api/socio/status")
                        .header("Authorization", "Bearer " + entrenadorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.rol").value("entrenador"));

        mockMvc.perform(get("/api/admin/status")
                        .header("Authorization", "Bearer " + entrenadorToken))
                .andExpect(status().isForbidden());

        // Admin accede a /api/admin/status (200)
        mockMvc.perform(get("/api/admin/status")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.module").value("admin"))
                .andExpect(jsonPath("$.message", containsString("Administrador")));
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
