package cl.mastermartini.categorias;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Pruebas de integración del CRUD de categorías y de su seguridad (H2 en memoria, sin carga inicial). */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:categoriastest;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "categorias.semilla=false"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CategoriaControladorTest {

    @Autowired
    MockMvc mvc;

    @Value("${jwt.secret}")
    String secreto;

    private String admin() { return "Bearer " + TokenPrueba.con(secreto, "ADMIN"); }

    private String json(String nombre, String tipo) {
        return """
            {"nombre":"%s","descripcion":"Categoría de prueba.","tipo":"%s"}
            """.formatted(nombre, tipo);
    }

    @Test
    void crearYListarDevuelveLaCategoriaConIdAsignado() throws Exception {
        mvc.perform(post("/api/categorias").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(json("Chocolatería", "Producto")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.activa", is(true)));

        mvc.perform(get("/api/categorias")) // las lecturas no piden token
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void listarPorTipoFiltraLasCategorias() throws Exception {
        mvc.perform(post("/api/categorias").header("Authorization", admin())
                .contentType(MediaType.APPLICATION_JSON).content(json("Chocolatería", "Producto")));
        mvc.perform(post("/api/categorias").header("Authorization", admin())
                .contentType(MediaType.APPLICATION_JSON).content(json("Galletas", "Receta")));

        mvc.perform(get("/api/categorias").param("tipo", "producto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre", is("Chocolatería")));
    }

    @Test
    void datosInvalidosDevuelven400ConErroresPorCampo() throws Exception {
        mvc.perform(post("/api/categorias").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(json("", "Otro")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", is("Revisa los datos enviados.")))
                .andExpect(jsonPath("$.errores.nombre", notNullValue()))
                .andExpect(jsonPath("$.errores.tipo", is("El tipo debe ser Receta, Video, Curso o Producto.")));
    }

    @Test
    void nombreRepetidoEnElMismoTipoDevuelve409PeroEnOtroTipoSePermite() throws Exception {
        mvc.perform(post("/api/categorias").header("Authorization", admin())
                .contentType(MediaType.APPLICATION_JSON).content(json("Galletas", "Receta"))).andExpect(status().isCreated());
        mvc.perform(post("/api/categorias").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(json("galletas", "Receta")))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/categorias").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(json("Galletas", "Producto")))
                .andExpect(status().isCreated());
    }

    @Test
    void actualizarCambiaLosDatosYEliminarDevuelve204() throws Exception {
        String respuesta = mvc.perform(post("/api/categorias").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(json("Heladería", "Receta")))
                .andReturn().getResponse().getContentAsString();
        String id = respuesta.replaceAll(".*\"id\":(\\d+).*", "$1");

        mvc.perform(put("/api/categorias/" + id).header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(json("Gelatos", "Receta")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Gelatos")));

        mvc.perform(delete("/api/categorias/" + id).header("Authorization", admin())).andExpect(status().isNoContent());
        mvc.perform(delete("/api/categorias/" + id).header("Authorization", admin())).andExpect(status().isNotFound());
    }

    @Test
    void categoriaInexistenteDevuelve404ConMensaje() throws Exception {
        mvc.perform(get("/api/categorias/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje", is("No existe la categoría con id 999.")));
    }

    @Test
    void escrituraSinTokenDevuelve401YConTokenDeUsuarioComunDevuelve403() throws Exception {
        mvc.perform(post("/api/categorias").contentType(MediaType.APPLICATION_JSON).content(json("Galletas", "Receta")))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/categorias").header("Authorization", "Bearer " + TokenPrueba.con(secreto, "USER"))
                        .contentType(MediaType.APPLICATION_JSON).content(json("Galletas", "Receta")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/categorias").header("Authorization", "Bearer token.falso.123")
                        .contentType(MediaType.APPLICATION_JSON).content(json("Galletas", "Receta")))
                .andExpect(status().isUnauthorized());
    }
}
