package co.makuchi.api.integracion;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas de integración contra MySQL con los datos de 03_datos_prueba.sql. Se ejecutan solo cuando existe la
 * variable MAKUCHI_IT=true (lo hace el flujo de GitHub Actions).
 */
@SpringBootTest
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "MAKUCHI_IT", matches = "true")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ApiIntegracionTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;

    private String token(String usuario, String variable) throws Exception {
        String cuerpo = json.writeValueAsString(java.util.Map.of("usuario", usuario, "contrasena", System.getenv(variable)));
        String respuesta = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(respuesta).get("token").asText();
    }

    @Test
    @Order(1)
    void loginCorrectoResponde200() throws Exception {
        String cuerpo = json.writeValueAsString(java.util.Map.of("usuario", "admin", "contrasena", System.getenv("MAKUCHI_DEMO_CLAVE_ADMIN")));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Autenticación satisfactoria."))
                .andExpect(jsonPath("$.rol").value("ADMINISTRADOR"));
    }

    @Test
    @Order(2)
    void loginIncorrectoResponde401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"usuario\":\"admin\",\"contrasena\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Error en la autenticación: usuario o contraseña incorrectos."));
    }

    @Test
    @Order(3)
    void sinTokenResponde401() throws Exception {
        mvc.perform(get("/api/productos")).andExpect(status().isUnauthorized());
    }

    @Test
    @Order(4)
    void vendedorNoEntraAlPanel() throws Exception {
        mvc.perform(get("/api/panel").header("Authorization", token("vendedor1", "MAKUCHI_DEMO_CLAVE_VENDEDOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(5)
    void consultaProductos() throws Exception {
        mvc.perform(get("/api/productos").param("q", "arroz").header("Authorization", token("vendedor1", "MAKUCHI_DEMO_CLAVE_VENDEDOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nombre", hasItem("Arroz Diana 500 g")));
    }

    @Test
    @Order(6)
    void registraVentaCombinadaYCalculaVuelto() throws Exception {
        String venta = """
                {"items":[{"idProducto":1,"cantidad":2},{"idProducto":3,"cantidad":1}],
                 "pagos":[{"medioPago":"EFECTIVO","valor":6500,"valorRecibido":10000},
                          {"medioPago":"NEQUI","valor":5000,"numeroComprobante":"M777001"}]}""";
        mvc.perform(post("/api/ventas").header("Authorization", token("vendedor1", "MAKUCHI_DEMO_CLAVE_VENDEDOR"))
                .contentType(MediaType.APPLICATION_JSON).content(venta))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(11500))
                .andExpect(jsonPath("$.vuelto").value(3500));
    }

    @Test
    @Order(7)
    void rechazaVentaSinExistencia() throws Exception {
        String venta = """
                {"items":[{"idProducto":5,"cantidad":999}],"pagos":[{"medioPago":"EFECTIVO","valor":2497500}]}""";
        mvc.perform(post("/api/ventas").header("Authorization", token("vendedor1", "MAKUCHI_DEMO_CLAVE_VENDEDOR"))
                .contentType(MediaType.APPLICATION_JSON).content(venta))
                .andExpect(status().isConflict());
    }

    @Test
    @Order(8)
    void validaDatosDelCliente() throws Exception {
        mvc.perform(post("/api/clientes").header("Authorization", token("admin", "MAKUCHI_DEMO_CLAVE_ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"\",\"telefono\":\"12\",\"cupo\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.telefono").exists())
                .andExpect(jsonPath("$.errores.cupo").exists());
    }

    @Test
    @Order(9)
    void fiadoSobreCupoQuedaPendienteYSeAprueba() throws Exception {
        String admin = token("admin", "MAKUCHI_DEMO_CLAVE_ADMIN");
        String respuesta = mvc.perform(post("/api/fiados").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content("{\"idCliente\":1,\"valor\":200000}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andReturn().getResponse().getContentAsString();
        JsonNode fiado = json.readTree(respuesta);
        mvc.perform(patch("/api/fiados/" + fiado.get("idFiado").asInt() + "/autorizacion").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content("{\"aprobar\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("VIGENTE"));
    }

    @Test
    @Order(10)
    void abonoMayorQueSaldoResponde409() throws Exception {
        mvc.perform(post("/api/abonos").header("Authorization", token("admin", "MAKUCHI_DEMO_CLAVE_ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"idCliente\":2,\"valor\":5000,\"medioPago\":\"EFECTIVO\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("El cliente no tiene saldo pendiente."));
    }

    @Test
    @Order(11)
    void estadoCuentaMuestraMovimientos() throws Exception {
        mvc.perform(get("/api/clientes/1/estado-cuenta").header("Authorization", token("admin", "MAKUCHI_DEMO_CLAVE_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movimientos.length()").value(3));
    }
}
