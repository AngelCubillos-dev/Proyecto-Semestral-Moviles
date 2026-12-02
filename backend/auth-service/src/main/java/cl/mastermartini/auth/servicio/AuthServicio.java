package cl.mastermartini.auth.servicio;

import cl.mastermartini.auth.error.ConflictoException;
import cl.mastermartini.auth.error.NoAutenticadoException;
import cl.mastermartini.auth.error.ValidacionNegocioException;
import cl.mastermartini.auth.modelo.*;
import cl.mastermartini.auth.repositorio.UsuarioRepositorio;
import cl.mastermartini.auth.seguridad.TokenServicio;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Reglas: el correo es único (409), el dominio reservado solo lo pueden usar los administradores
 * autorizados (400) y las credenciales incorrectas responden 401 sin decir cuál de los dos datos falló.
 */
@Service
public class AuthServicio {

    private final UsuarioRepositorio repositorio;
    private final PasswordEncoder codificador;
    private final TokenServicio tokens;
    private final Set<String> correosAdmin;
    private final String dominioReservado;

    public AuthServicio(UsuarioRepositorio repositorio, PasswordEncoder codificador, TokenServicio tokens,
                        @Value("${auth.admin-emails:}") String correosAdmin,
                        @Value("${auth.dominio-reservado:admin.com}") String dominioReservado) {
        this.repositorio = repositorio;
        this.codificador = codificador;
        this.tokens = tokens;
        this.correosAdmin = Arrays.stream(correosAdmin.split(","))
                .map(s -> s.trim().toLowerCase())
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
        this.dominioReservado = dominioReservado.trim().toLowerCase();
    }

    @Transactional
    public AuthRespuesta registrar(RegistroSolicitud datos) {
        String email = datos.email().trim().toLowerCase();
        boolean esAdmin = correosAdmin.contains(email);
        if (email.endsWith("@" + dominioReservado) && !esAdmin) {
            throw new ValidacionNegocioException("email", "Ese dominio está reservado para administradores autorizados.");
        }
        if (repositorio.existsByEmail(email)) {
            throw new ConflictoException("Este correo ya está registrado.");
        }
        String telefono = datos.telefono() == null ? "" : datos.telefono().replace(" ", "");
        Usuario usuario = repositorio.save(new Usuario(
                datos.nombre().trim(), email, telefono,
                codificador.encode(datos.password()), esAdmin ? "ADMIN" : "USER"));
        return respuesta(usuario);
    }

    @Transactional(readOnly = true)
    public AuthRespuesta iniciarSesion(LoginSolicitud datos) {
        Usuario usuario = repositorio.findByEmail(datos.email().trim().toLowerCase())
                .filter(u -> codificador.matches(datos.password(), u.getPasswordHash()))
                .orElseThrow(() -> new NoAutenticadoException("Correo o contraseña incorrectos."));
        return respuesta(usuario);
    }

    /** Devuelve el usuario dueño del token ("Authorization: Bearer ..."). */
    @Transactional(readOnly = true)
    public UsuarioRespuesta usuarioActual(String cabeceraAuthorization) {
        if (cabeceraAuthorization == null || !cabeceraAuthorization.startsWith("Bearer ")) {
            throw new NoAutenticadoException("Debes iniciar sesión.");
        }
        try {
            Claims datos = tokens.leer(cabeceraAuthorization.substring(7).trim());
            Long id = Long.valueOf(datos.getSubject());
            return repositorio.findById(id)
                    .map(UsuarioRespuesta::de)
                    .orElseThrow(() -> new NoAutenticadoException("La cuenta ya no existe."));
        } catch (JwtException | IllegalArgumentException ex) {
            throw new NoAutenticadoException("La sesión no es válida o expiró. Inicia sesión nuevamente.");
        }
    }

    private AuthRespuesta respuesta(Usuario usuario) {
        return new AuthRespuesta(tokens.generar(usuario), "Bearer", tokens.getExpiracionSegundos(),
                UsuarioRespuesta.de(usuario));
    }
}
