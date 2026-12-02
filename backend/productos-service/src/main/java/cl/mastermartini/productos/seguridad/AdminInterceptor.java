package cl.mastermartini.productos.seguridad;

import cl.mastermartini.productos.error.NoAutenticadoException;
import cl.mastermartini.productos.error.ProhibidoException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

/**
 * Las lecturas (GET) son públicas; crear, editar y eliminar exigen un token de un administrador.
 * Se puede desactivar con seguridad.exigir-admin=false (solo para pruebas locales).
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    private static final Set<String> METODOS_PUBLICOS = Set.of("GET", "HEAD", "OPTIONS");

    private final VerificadorToken verificador;
    private final boolean exigirAdmin;

    public AdminInterceptor(VerificadorToken verificador,
                            @Value("${seguridad.exigir-admin:true}") boolean exigirAdmin) {
        this.verificador = verificador;
        this.exigirAdmin = exigirAdmin;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!exigirAdmin || METODOS_PUBLICOS.contains(request.getMethod())) return true;

        String cabecera = request.getHeader("Authorization");
        if (cabecera == null || !cabecera.startsWith("Bearer ")) {
            throw new NoAutenticadoException("Debes iniciar sesión para realizar esta acción.");
        }
        Claims datos;
        try {
            datos = verificador.leer(cabecera.substring(7).trim());
        } catch (JwtException | IllegalArgumentException ex) {
            throw new NoAutenticadoException("La sesión no es válida o expiró. Inicia sesión nuevamente.");
        }
        if (!"ADMIN".equals(datos.get("rol", String.class))) {
            throw new ProhibidoException("Solo un administrador puede realizar esta acción.");
        }
        return true;
    }
}
