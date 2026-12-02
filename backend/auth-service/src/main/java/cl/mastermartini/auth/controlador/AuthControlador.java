package cl.mastermartini.auth.controlador;

import cl.mastermartini.auth.modelo.*;
import cl.mastermartini.auth.servicio.AuthServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthControlador {

    private final AuthServicio servicio;

    public AuthControlador(AuthServicio servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthRespuesta registrar(@Valid @RequestBody RegistroSolicitud solicitud) {
        return servicio.registrar(solicitud);
    }

    @PostMapping("/login")
    public AuthRespuesta login(@Valid @RequestBody LoginSolicitud solicitud) {
        return servicio.iniciarSesion(solicitud);
    }

    /** Perfil del usuario del token; la app lo usa para comprobar que la sesión sigue vigente. */
    @GetMapping("/me")
    public UsuarioRespuesta yo(@RequestHeader(value = "Authorization", required = false) String autorizacion) {
        return servicio.usuarioActual(autorizacion);
    }
}
