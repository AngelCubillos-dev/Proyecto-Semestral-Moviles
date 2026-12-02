package cl.mastermartini.categorias;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import java.nio.charset.StandardCharsets;
import java.util.Date;

/** Genera tokens como los de auth-service para probar la seguridad sin levantar ese servicio. */
final class TokenPrueba {

    private TokenPrueba() { }

    static String con(String secreto, String rol) {
        return Jwts.builder()
                .subject("1")
                .claim("rol", rol)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }
}
