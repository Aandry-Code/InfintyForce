package com.infiniteforce.gym;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.infiniteforce.gym.entity.Producto;
import com.infiniteforce.gym.entity.Rol;
import com.infiniteforce.gym.entity.Usuario;
import com.infiniteforce.gym.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TiendaAndAdminIntegrationTest {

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
    private SolicitudRutinaRepository solicitudRutinaRepository;

    @Autowired
    private PedidoDetalleRepository pedidoDetalleRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Producto proteina;

    @BeforeEach
    void setUp() {
        cleanDatabase();

        usuarioRepository.save(Usuario.builder()
                .nombre("Administrador General")
                .email("admin@infiniteforce.com")
                .passwordHash(passwordEncoder.encode("admin123"))
                .rol(Rol.ADMIN)
                .build());

        usuarioRepository.save(Usuario.builder()
                .nombre("Alex Rivera")
                .email("socio@infiniteforce.com")
                .passwordHash(passwordEncoder.encode("socio123"))
                .rol(Rol.SOCIO)
                .build());

        proteina = productoRepository.save(Producto.builder()
                .nombre("Whey Protein Isolate")
                .categoria("Suplementos")
                .precio(new BigDecimal("189.90"))
                .stock(3)
                .build());
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }

    private void cleanDatabase() {
        pedidoDetalleRepository.deleteAll();
        pedidoRepository.deleteAll();
        productoRepository.deleteAll();
        solicitudRutinaRepository.deleteAll();
        asistenciaRepository.deleteAll();
        membresiaRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    @Test
    void checkoutFailsWith400WhenStockIsInsufficientAndDoesNotDecrement() throws Exception {
        String socioToken = loginAndGetToken("socio@infiniteforce.com", "socio123");

        mockMvc.perform(post("/api/tienda/checkout")
                        .header("Authorization", "Bearer " + socioToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "items", List.of(Map.of("id", proteina.getId(), "cantidad", 10)),
                                "metodoPago", "Yape / Plin"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Stock insuficiente")));

        Producto refreshed = productoRepository.findById(proteina.getId()).orElseThrow();
        assertEquals(3, refreshed.getStock());
    }

    @Test
    void adminCannotRegisterDuplicateEmailAndSocioIsForbiddenFromAdmin() throws Exception {
        String adminToken = loginAndGetToken("admin@infiniteforce.com", "admin123");
        String socioToken = loginAndGetToken("socio@infiniteforce.com", "socio123");

        // Socio cannot access admin endpoints
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + socioToken))
                .andExpect(status().isForbidden());

        // Duplicate email -> 400
        mockMvc.perform(post("/api/admin/registrar-socio")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "nombre", "Otro Socio",
                                "email", "socio@infiniteforce.com",
                                "password", "clave123",
                                "rol", "socio",
                                "tipoMembresia", "Mensual"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Ya existe una cuenta")));
    }

    @Test
    void fullE2EAdminCreatesProductSocioBuysAndAdminCollectsPayment() throws Exception {
        String adminToken = loginAndGetToken("admin@infiniteforce.com", "admin123");
        String socioToken = loginAndGetToken("socio@infiniteforce.com", "socio123");

        // 1. Admin creates product with image
        MockMultipartFile imageFile = new MockMultipartFile(
                "imagen",
                "creatina.png",
                "image/png",
                new byte[]{1, 2, 3, 4}
        );

        MvcResult createProdRes = mockMvc.perform(multipart("/api/productos")
                        .file(imageFile)
                        .param("nombre", "Creatina Monohidratada 300g")
                        .param("categoria", "Suplementos")
                        .param("precio", "95.00")
                        .param("stock", "10")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.producto.imagenUrl", containsString("/img/productos/prod_")))
                .andReturn();

        int nuevoProductoId = objectMapper.readTree(createProdRes.getResponse().getContentAsString())
                .get("producto").get("id").asInt();

        // 2. Socio lists products and buys 2 units
        mockMvc.perform(get("/api/productos")
                        .header("Authorization", "Bearer " + socioToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productos", hasSize(2)));

        mockMvc.perform(post("/api/tienda/checkout")
                        .header("Authorization", "Bearer " + socioToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "items", List.of(Map.of("id", nuevoProductoId, "cantidad", 2)),
                                "metodoPago", "Efectivo en Recepción"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigoTicket", containsString("IFG-")))
                .andExpect(jsonPath("$.total").value(190.00));

        assertEquals(8, productoRepository.findById(nuevoProductoId).orElseThrow().getStock());

        // 3. Admin checks dashboard, inspects detail, and marks order as Pagado
        MvcResult dashRes = mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pedidos", hasSize(1)))
                .andReturn();

        int pedidoId = objectMapper.readTree(dashRes.getResponse().getContentAsString())
                .get("pedidos").get(0).get("id").asInt();

        mockMvc.perform(get("/api/admin/pedidos/" + pedidoId + "/detalle")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.articulos", hasSize(1)))
                .andExpect(jsonPath("$.articulos[0].nombre").value("Creatina Monohidratada 300g"));

        mockMvc.perform(post("/api/admin/pedidos/cobrar")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("pedidoId", pedidoId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("Pagado")));

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.metricas.ingresosRecaudados").value(190.00));
    }

    @Test
    void adminCancelsPendingTicketRestoresStockAndBlocksDoubleCancel() throws Exception {
        String adminToken = loginAndGetToken("admin@infiniteforce.com", "admin123");
        String socioToken = loginAndGetToken("socio@infiniteforce.com", "socio123");

        mockMvc.perform(post("/api/tienda/checkout")
                        .header("Authorization", "Bearer " + socioToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "items", List.of(Map.of("id", proteina.getId(), "cantidad", 2)),
                                "metodoPago", "Efectivo en Recepción"
                        ))))
                .andExpect(status().isCreated());

        assertEquals(1, productoRepository.findById(proteina.getId()).orElseThrow().getStock());

        MvcResult dashRes = mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.metricas.ingresosRecaudados").value(0))
                .andReturn();

        int pedidoId = objectMapper.readTree(dashRes.getResponse().getContentAsString())
                .get("pedidos").get(0).get("id").asInt();

        mockMvc.perform(post("/api/admin/pedidos/cancelar")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("pedidoId", pedidoId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("cancelado y stock restaurado")));

        assertEquals(3, productoRepository.findById(proteina.getId()).orElseThrow().getStock());

        // Second cancel -> 400
        mockMvc.perform(post("/api/admin/pedidos/cancelar")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("pedidoId", pedidoId))))
                .andExpect(status().isBadRequest());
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
