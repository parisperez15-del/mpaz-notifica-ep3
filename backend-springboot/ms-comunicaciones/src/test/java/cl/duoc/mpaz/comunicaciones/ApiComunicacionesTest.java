package cl.duoc.mpaz.comunicaciones;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pruebas de integración del microservicio (base H2 en memoria, independiente de la de desarrollo). */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:pruebas;DB_CLOSE_DELAY=-1")
class ApiComunicacionesTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    private String token(String usuario, String clave) throws Exception {
        String respuesta = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"" + usuario + "\",\"clave\":\"" + clave + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode nodo = json.readTree(respuesta);
        return "Bearer " + nodo.get("token").asText();
    }

    @Test
    void healthRespondeOk() throws Exception {
        mvc.perform(get("/health")).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("ok"));
    }

    @Test
    void loginIncorrectoEs401() throws Exception {
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"inspectoria@mpaznotifica.cl\",\"clave\":\"mala123\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Correo o clave incorrectos"));
    }

    @Test
    void sinTokenEs401() throws Exception {
        mvc.perform(get("/apoderados")).andExpect(status().isUnauthorized());
    }

    @Test
    void inspectoriaListaLosSeisApoderados() throws Exception {
        mvc.perform(get("/apoderados").header("Authorization", token("inspectoria@mpaznotifica.cl", "inspectoria123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6));
    }

    @Test
    void profesorNoPuedeEmitirAColegioCompleto() throws Exception {
        String cuerpo = "{\"id\":\"" + UUID.randomUUID() + "\",\"asunto\":\"Aviso general\",\"cuerpo\":\"Texto del aviso\","
                + "\"tipo\":\"PEDAGOGICA\",\"alcance\":\"COLEGIO_COMPLETO\",\"envios\":[]}";
        mvc.perform(post("/comunicaciones").contentType(MediaType.APPLICATION_JSON).content(cuerpo)
                        .header("Authorization", token("profesor.4basicoA@mpaznotifica.cl", "profesor123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void inspectoriaCreaComunicadoYElServidorFijaLaFecha() throws Exception {
        String id = UUID.randomUUID().toString();
        String cuerpo = "{\"id\":\"" + id + "\",\"asunto\":\"Reunión general\",\"cuerpo\":\"Se cita a reunión\","
                + "\"tipo\":\"CITACION\",\"alcance\":\"CURSO\",\"destino\":\"4° Básico A\","
                + "\"envios\":[{\"apoderadoId\":\"AP1\",\"canal\":\"EMAIL\",\"estado\":\"DESPACHADO\",\"detalle\":\"ok\"}]}";
        String auth = token("inspectoria@mpaznotifica.cl", "inspectoria123");
        mvc.perform(post("/comunicaciones").contentType(MediaType.APPLICATION_JSON).content(cuerpo).header("Authorization", auth))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.comunicacion.autorId").value("U1"))
                .andExpect(jsonPath("$.resumen.despachados").value(1));
        // El mismo id otra vez: 409
        mvc.perform(post("/comunicaciones").contentType(MediaType.APPLICATION_JSON).content(cuerpo).header("Authorization", auth))
                .andExpect(status().isConflict());
        // RN-02: no se puede borrar
        mvc.perform(delete("/comunicaciones/" + id).header("Authorization", auth))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void canalSinContactoValidoEs422() throws Exception {
        // AP4 tiene el teléfono incompleto: no puede pasar a WhatsApp.
        mvc.perform(patch("/apoderados/AP4/canal").contentType(MediaType.APPLICATION_JSON).content("{\"canal\":\"WHATSAPP\"}")
                        .header("Authorization", token("inspectoria@mpaznotifica.cl", "inspectoria123")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.campo").value("canal"));
    }

    @Test
    void profesorNoPuedeCambiarCanal() throws Exception {
        mvc.perform(patch("/apoderados/AP1/canal").contentType(MediaType.APPLICATION_JSON).content("{\"canal\":\"SMS\"}")
                        .header("Authorization", token("profesor.4basicoA@mpaznotifica.cl", "profesor123")))
                .andExpect(status().isForbidden());
    }
}
