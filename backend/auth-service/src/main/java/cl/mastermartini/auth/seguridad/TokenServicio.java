package cl.mastermartini.auth.seguridad;

import cl.mastermartini.auth.modelo.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/** Crea y valida tokens JWT firmados con HMAC-SHA256. */
@Component
public class TokenServicio {

    private final SecretKey clave;
    private final long expiracionSegundos;

    public TokenServicio(@Value("${jwt.secret}") String secreto,
                         @Value("${jwt.expiracion-minutos:720}") long expiracionMinutos) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.expiracionSegundos = expiracionMinutos * 60;
    }

    public String generar(Usuario usuario) {
        long ahora = System.currentTimeMillis();
        return Jwts.builder()
                .subject(String.valueOf(usuario.getId()))
                .claim("email", usuario.getEmail())
                .claim("rol", usuario.getRol())
                .issuedAt(new Date(ahora))
                .expiration(new Date(ahora + expiracionSegundos * 1000))
                .signWith(clave)
                .compact();
    }

    public long getExpiracionSegundos() { return expiracionSegundos; }

    /** Lanza JwtException si el token es inválido, fue alterado o está vencido. */
    public Claims leer(String token) throws JwtException {
        return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
    }
}
