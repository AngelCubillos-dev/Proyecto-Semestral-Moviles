package cl.mastermartini.cursos;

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

/** puuebas de integración de cursos e inscripciones (H2 en memoria). */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:cursostest;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CursoControladorTest {

    @Autowired
    MockMvc mvc;

    private String curso(String titulo, int cupos) {
        return """
            {"titulo":"%s","categoria":"Pastelería","descripcion":"Curso práctico.","imagen":"curso",
             "nivel":"Básico","minutos":120,"cupos":%d,"modalidades":"Presencial,Online","leccionIds":""}
            """.formatted(titulo, cupos);
    }

    private String crear(String titulo, int cupos) throws Exception {
        String r = mvc.perform(post("/api/cursos").contentType(MediaType.APPLICATION_JSON).content(curso(titulo, cupos)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return r.replaceAll(".*\"id\":(\\d+).*", "$1");
    }

    private String inscripcion(String nombre, String email) {
        return "{\"nombre\":\"" + nombre + "\",\"email\":\"" + email + "\"}";
    }

    @Test
    void crearCursoDevuelveCuposDisponiblesIgualesALosCupos() throws Exception {
        mvc.perform(post("/api/cursos").contentType(MediaType.APPLICATION_JSON).content(curso("Pastelería básica", 10)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inscritos", is(0)))
                .andExpect(jsonPath("$.cuposDisponibles", is(10)));
    }

    @Test
    void cursoInvalidoDevuelve400ConErroresPorCampo() throws Exception {
        String invalido = "{\"titulo\":\"\",\"categoria\":\"\",\"descripcion\":\"\",\"nivel\":\"Experto\",\"minutos\":0,\"cupos\":0,\"modalidades\":\"\"}";
        mvc.perform(post("/api/cursos").contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.titulo", notNullValue()))
                .andExpect(jsonPath("$.errores.nivel", is("El nivel debe ser Básico, Intermedio o Avanzado.")))
                .andExpect(jsonPath("$.errores.cupos", notNullValue()));
    }

    @Test
    void inscribirDescuentaUnCupoYDevuelve201() throws Exception {
        String id = crear("Chocolatería", 2);
        mvc.perform(post("/api/cursos/" + id + "/inscripciones").contentType(MediaType.APPLICATION_JSON)
                        .content(inscripcion("Ana Prueba", "ana@ejemplo.cl")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cursoId", is(Integer.parseInt(id))))
                .andExpect(jsonPath("$.email", is("ana@ejemplo.cl")));
        mvc.perform(get("/api/cursos/" + id))
                .andExpect(jsonPath("$.inscritos", is(1)))
                .andExpect(jsonPath("$.cuposDisponibles", is(1)));
    }

    @Test
    void sinCuposDevuelve409() throws Exception {
        String id = crear("Cupo único", 1);
        mvc.perform(post("/api/cursos/" + id + "/inscripciones").contentType(MediaType.APPLICATION_JSON)
                .content(inscripcion("Ana", "ana@ejemplo.cl"))).andExpect(status().isCreated());
        mvc.perform(post("/api/cursos/" + id + "/inscripciones").contentType(MediaType.APPLICATION_JSON)
                        .content(inscripcion("Beto", "beto@ejemplo.cl")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", is("El curso no tiene cupos disponibles.")));
    }

    @Test
    void mismoCorreoDosVecesDevuelve409() throws Exception {
        String id = crear("Repetido", 5);
        mvc.perform(post("/api/cursos/" + id + "/inscripciones").contentType(MediaType.APPLICATION_JSON)
                .content(inscripcion("Ana", "ana@ejemplo.cl"))).andExpect(status().isCreated());
        mvc.perform(post("/api/cursos/" + id + "/inscripciones").contentType(MediaType.APPLICATION_JSON)
                        .content(inscripcion("Ana otra vez", "ANA@ejemplo.cl")))
                .andExpect(status().isConflict());
    }

    @Test
    void correoInvalidoDevuelve400() throws Exception {
        String id = crear("Validación", 5);
        mvc.perform(post("/api/cursos/" + id + "/inscripciones").contentType(MediaType.APPLICATION_JSON)
                        .content(inscripcion("Ana", "no-es-correo")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.email", notNullValue()));
    }

    @Test
    void cursoInexistenteDevuelve404() throws Exception {
        mvc.perform(post("/api/cursos/99/inscripciones").contentType(MediaType.APPLICATION_JSON)
                        .content(inscripcion("Ana", "ana@ejemplo.cl")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje", is("No existe el curso con id 99.")));
    }

    @Test
    void noSePuedenBajarLosCuposPorDebajoDeLosInscritos() throws Exception {
        String id = crear("Cupos fijos", 3);
        mvc.perform(post("/api/cursos/" + id + "/inscripciones").contentType(MediaType.APPLICATION_JSON)
                .content(inscripcion("Ana", "ana@ejemplo.cl"))).andExpect(status().isCreated());
        mvc.perform(post("/api/cursos/" + id + "/inscripciones").contentType(MediaType.APPLICATION_JSON)
                .content(inscripcion("Beto", "beto@ejemplo.cl"))).andExpect(status().isCreated());
        mvc.perform(put("/api/cursos/" + id).contentType(MediaType.APPLICATION_JSON).content(curso("Cupos fijos", 1)))
                .andExpect(status().isConflict());
    }

    @Test
    void eliminarCursoDevuelve204YLuego404() throws Exception {
        String id = crear("Para borrar", 3);
        mvc.perform(delete("/api/cursos/" + id)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/cursos/" + id)).andExpect(status().isNotFound());
    }
}
