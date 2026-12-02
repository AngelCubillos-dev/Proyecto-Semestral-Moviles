package cl.mastermartini.recetas;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** pruebas de integración del CRUD de recetas (usa una base H2 en memoria, ver application.properties de test). */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:recetastest;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class RecetaControladorTest {

    @Autowired
    MockMvc mvc;

    private String json(String titulo) {
        return """
            {"titulo":"%s","categoria":"Chocolatería","descripcion":"Brownie denso y húmedo.",
             "imagen":"brownie","dificultad":"Fácil","minutos":45,"porciones":16,
             "ingredientes":"Chocolate: 200 g\\nHuevos: 4","pasos":"Mezclar\\nHornear"}
            """.formatted(titulo);
    }

    @Test
    void crearYListarDevuelveLaRecetaConIdAsignado() throws Exception {
        mvc.perform(post("/api/recetas").contentType(MediaType.APPLICATION_JSON).content(json("Brownie húmedo")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.titulo", is("Brownie húmedo")));

        mvc.perform(get("/api/recetas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void datosInvalidosDevuelven400ConErroresPorCampo() throws Exception {
        String invalido = """
            {"titulo":"","categoria":"","descripcion":"x","imagen":"a","dificultad":"Imposible",
             "minutos":0,"porciones":0,"ingredientes":"","pasos":""}
            """;
        mvc.perform(post("/api/recetas").contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", is("Revisa los datos enviados.")))
                .andExpect(jsonPath("$.errores.titulo", notNullValue()))
                .andExpect(jsonPath("$.errores.dificultad", is("La dificultad debe ser Fácil, Media o Difícil.")))
                .andExpect(jsonPath("$.errores.minutos", notNullValue()));
    }

    @Test
    void tituloRepetidoDevuelve409() throws Exception {
        mvc.perform(post("/api/recetas").contentType(MediaType.APPLICATION_JSON).content(json("Tiramisú")))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/recetas").contentType(MediaType.APPLICATION_JSON).content(json("tiramisú")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    @Test
    void actualizarCambiaLosDatosYEliminarDevuelve204() throws Exception {
        String respuesta = mvc.perform(post("/api/recetas").contentType(MediaType.APPLICATION_JSON).content(json("Cheesecake")))
                .andReturn().getResponse().getContentAsString();
        String id = respuesta.replaceAll(".*\"id\":(\\d+).*", "$1");

        mvc.perform(put("/api/recetas/" + id).contentType(MediaType.APPLICATION_JSON).content(json("Cheesecake de frutilla")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo", is("Cheesecake de frutilla")));

        mvc.perform(delete("/api/recetas/" + id)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/recetas/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void recetaInexistenteDevuelve404ConMensaje() throws Exception {
        mvc.perform(put("/api/recetas/999").contentType(MediaType.APPLICATION_JSON).content(json("Algo")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje", is("No existe la receta con id 999.")));
    }
}
