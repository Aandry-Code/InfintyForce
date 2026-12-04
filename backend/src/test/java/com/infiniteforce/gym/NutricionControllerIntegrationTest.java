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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NutricionControllerIntegrationTest {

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
                .nombre("Alex Rivera")
                .email("socio@infiniteforce.com")
                .passwordHash(passwordEncoder.encode("socio123"))
                .rol(Rol.SOCIO)
                .peso(new BigDecimal("76.50"))
                .altura(new BigDecimal("175.00"))
                .edad(26)
                .genero("Masculino")
                .build());
    }

    @Test
    void obtieneYActualizaBiometriaConValidacionesEstrictas() throws Exception {
        String token = obtenerToken("socio@infiniteforce.com", "socio123");

        // 1. Obtener biometria actual
        mockMvc.perform(get("/api/nutricion/biometria")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.peso").value(76.5))
                .andExpect(jsonPath("$.altura").value(175.0))
                .andExpect(jsonPath("$.edad").value(26))
                .andExpect(jsonPath("$.genero").value("Masculino"));

        // 2. Rechazar valores fuera de rango y genero invalido (400)
        String invalidBody = objectMapper.writeValueAsString(Map.of(
                "peso", 350.0,
                "altura", 50.0,
                "edad", 10,
                "genero", "Otro"
        ));
        mockMvc.perform(post("/api/nutricion/actualizar-biometria")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors.peso").exists())
                .andExpect(jsonPath("$.errors.altura").exists())
                .andExpect(jsonPath("$.errors.edad").exists())
                .andExpect(jsonPath("$.errors.genero").exists());

        // 3. Actualizacion valida (200)
        String validBody = objectMapper.writeValueAsString(Map.of(
                "peso", 74.5,
                "altura", 176.0,
                "edad", 27,
                "genero", "Masculino"
        ));
        mockMvc.perform(post("/api/nutricion/actualizar-biometria")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.peso").value(74.5))
                .andExpect(jsonPath("$.edad").value(27));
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
