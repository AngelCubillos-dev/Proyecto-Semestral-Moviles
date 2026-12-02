package cl.mastermartini.auth;

import com.jayway.jsonpath.JsonPath;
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

/** Pruebas de integración de registro, login y perfil (base H2 en memoria). */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:authtest;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AuthControladorTest {

    @Autowired
    MockMvc mvc;

    private String registro(String nombre, String email, String password) {
        return """
            {"nombre":"%s","email":"%s","telefono":"912345678","password":"%s"}
            """.formatted(nombre, email, password);
    }

    @Test
    void registrarDevuelveTokenYUsuarioSinContrasena() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("Ana Perez", "Ana@Correo.cl", "clave1234")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", not(emptyString())))
                .andExpect(jsonPath("$.tipo", is("Bearer")))
                .andExpect(jsonPath("$.usuario.email", is("ana@correo.cl")))
                .andExpect(jsonPath("$.usuario.rol", is("USER")))
                .andExpect(jsonPath("$.usuario.password").doesNotExist())
                .andExpect(jsonPath("$.usuario.passwordHash").doesNotExist());
    }

    @Test
    void correoRepetidoDevuelve409() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                .content(registro("Ana Perez", "ana@correo.cl", "clave1234"))).andExpect(status().isCreated());
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("Otra Ana", "ANA@correo.cl", "clave1234")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", is("Este correo ya está registrado.")));
    }

    @Test
    void datosInvalidosDevuelven400ConErroresPorCampo() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("A1", "no-es-correo", "corta")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", is("Revisa los datos enviados.")))
                .andExpect(jsonPath("$.errores.nombre", notNullValue()))
                .andExpect(jsonPath("$.errores.email", notNullValue()))
                .andExpect(jsonPath("$.errores.password", is("Debe tener al menos 8 caracteres, una letra y un número.")));
    }

    @Test
    void dominioReservadoSoloLoUsanLosAdministradoresAutorizados() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("Intruso Falso", "intruso@admin.com", "clave1234")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.email", is("Ese dominio está reservado para administradores autorizados.")));

        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("Angel Cubillos", "angelcubillos@admin.com", "clave1234")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario.rol", is("ADMIN")));
    }

    @Test
    void loginCorrectoEntregaTokenYLosIncorrectosDevuelven401() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                .content(registro("Ana Perez", "ana@correo.cl", "clave1234"))).andExpect(status().isCreated());

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@correo.cl\",\"password\":\"clave1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyString())));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@correo.cl\",\"password\":\"otraclave99\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje", is("Correo o contraseña incorrectos.")));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nadie@correo.cl\",\"password\":\"clave1234\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meDevuelveElUsuarioDelTokenYSinTokenDevuelve401() throws Exception {
        String respuesta = mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("Ana Perez", "ana@correo.cl", "clave1234")))
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(respuesta, "$.token");

        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("ana@correo.cl")));

        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer token.falso.123"))
                .andExpect(status().isUnauthorized());
    }
}
