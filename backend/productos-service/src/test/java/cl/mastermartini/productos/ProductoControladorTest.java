package cl.mastermartini.productos;

import cl.mastermartini.productos.cliente.CategoriaCliente;
import cl.mastermartini.productos.cliente.CategoriaCliente.CategoriaInfo;
import cl.mastermartini.productos.error.ServicioNoDisponibleException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Pruebas de integración del CRUD de productos; categorias-service se simula con un mock. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:productostest;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ProductoControladorTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    CategoriaCliente categorias;

    @Value("${jwt.secret}")
    String secreto;

    @BeforeEach
    void categoriaExisteSoloLaUno() {
        when(categorias.buscar(anyLong())).thenReturn(Optional.empty());
        when(categorias.buscar(1L)).thenReturn(Optional.of(new CategoriaInfo(1L, "Chocolatería", true)));
        when(categorias.buscar(2L)).thenReturn(Optional.of(new CategoriaInfo(2L, "Utensilios", false)));
    }

    private String admin() { return "Bearer " + TokenPrueba.con(secreto, "ADMIN"); }

    private String json(String nombre, long categoriaId) {
        return """
            {"nombre":"%s","descripcion":"Cobertura de chocolate semiamargo para repostería.",
             "imagen":"cobertura","precio":12990,"stock":25,"categoriaId":%d,"categoria":"ignorada"}
            """.formatted(nombre, categoriaId);
    }

    @Test
    void crearCompletaElNombreDeLaCategoriaDesdeElOtroServicio() throws Exception {
        mvc.perform(post("/api/productos").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(json("Cobertura 70%", 1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.categoria", is("Chocolatería")))
                .andExpect(jsonPath("$.activo", is(true)));

        mvc.perform(get("/api/productos")) // las lecturas no piden token
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void categoriaInexistenteOInactivaDevuelve400() throws Exception {
        mvc.perform(post("/api/productos").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(json("Producto A", 99)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.categoriaId", is("La categoría indicada no existe.")));

        mvc.perform(post("/api/productos").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(json("Producto B", 2)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.categoriaId", is("La categoría indicada está inactiva.")));
    }

    @Test
    void siCategoriasServiceNoRespondeDevuelve503() throws Exception {
        when(categorias.buscar(anyLong())).thenThrow(new ServicioNoDisponibleException("El servicio de categorías no está disponible."));
        mvc.perform(post("/api/productos").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(json("Producto A", 1)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status", is(503)));
    }

    @Test
    void datosInvalidosDevuelven400ConErroresPorCampo() throws Exception {
        String invalido = """
            {"nombre":"","descripcion":"","precio":0,"stock":-1}
            """;
        mvc.perform(post("/api/productos").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", is("Revisa los datos enviados.")))
                .andExpect(jsonPath("$.errores.nombre", notNullValue()))
                .andExpect(jsonPath("$.errores.precio", notNullValue()))
                .andExpect(jsonPath("$.errores.stock", is("El stock no puede ser negativo.")))
                .andExpect(jsonPath("$.errores.categoriaId", is("Selecciona una categoría.")));
    }

    @Test
    void nombreRepetidoDevuelve409() throws Exception {
        mvc.perform(post("/api/productos").header("Authorization", admin())
                .contentType(MediaType.APPLICATION_JSON).content(json("Cobertura 70%", 1))).andExpect(status().isCreated());
        mvc.perform(post("/api/productos").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(json("cobertura 70%", 1)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    @Test
    void filtrarPorCategoriaYPorTexto() throws Exception {
        mvc.perform(post("/api/productos").header("Authorization", admin())
                .contentType(MediaType.APPLICATION_JSON).content(json("Cobertura 70%", 1)));
        mvc.perform(post("/api/productos").header("Authorization", admin())
                .contentType(MediaType.APPLICATION_JSON).content(json("Chocolate blanco", 1)));

        mvc.perform(get("/api/productos").param("categoriaId", "1")).andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/productos").param("categoriaId", "5")).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/productos").param("q", "BLANCO"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre", is("Chocolate blanco")));
    }

    @Test
    void actualizarCambiaLosDatosYEliminarDevuelve204() throws Exception {
        String respuesta = mvc.perform(post("/api/productos").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(json("Cobertura 70%", 1)))
                .andReturn().getResponse().getContentAsString();
        String id = respuesta.replaceAll(".*\"id\":(\\d+).*", "$1");

        mvc.perform(put("/api/productos/" + id).header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(json("Cobertura 80%", 1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Cobertura 80%")));

        mvc.perform(delete("/api/productos/" + id).header("Authorization", admin())).andExpect(status().isNoContent());
        mvc.perform(delete("/api/productos/" + id).header("Authorization", admin())).andExpect(status().isNotFound());
    }

    @Test
    void productoInexistenteDevuelve404ConMensaje() throws Exception {
        mvc.perform(get("/api/productos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje", is("No existe el producto con id 999.")));
    }

    @Test
    void escrituraSinTokenDevuelve401YConTokenDeUsuarioComunDevuelve403() throws Exception {
        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON).content(json("Cobertura 70%", 1)))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/productos").header("Authorization", "Bearer " + TokenPrueba.con(secreto, "USER"))
                        .contentType(MediaType.APPLICATION_JSON).content(json("Cobertura 70%", 1)))
                .andExpect(status().isForbidden());
    }
}
