package cl.duoc.mastermartini.auth.security;

import cl.duoc.mastermartini.auth.model.Credencial;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private static final long EXPIRACION_SERVICIO = 60;

    private final SecretKey clave;

    private final String emisor;

    private final long expiracionSegundos;

    public JwtService(
            @Value("${auth.jwt.secret}") String secreto,
            @Value("${auth.jwt.emisor:mastermartini-auth}") String emisor,
            @Value("${auth.jwt.expiracion-segundos:7200}") long expiracionSegundos) {

        if (secreto == null || secreto.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "El secreto JWT debe tener al menos 32 caracteres (variable JWT_SECRET)");
        }
        if (expiracionSegundos <= 0) {
            throw new IllegalStateException("La expiración del token debe ser mayor que cero");
        }

        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.emisor = emisor;
        this.expiracionSegundos = expiracionSegundos;
    }

    public String generar(Credencial credencial) {
        return generar(
                credencial.getCorreo(),
                credencial.getRol(),
                credencial.getId(),
                credencial.getIdUsuario(),
                expiracionSegundos);
    }

    public String generar(String correo, String rol, Long idCredencial, Long idUsuario, long segundos) {
        Instant ahora = Instant.now();

        var constructor = Jwts.builder()
                .subject(correo)
                .issuer(emisor)
                .claim("rol", rol)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plusSeconds(segundos)));

        if (idCredencial != null) {
            constructor.claim("idCredencial", idCredencial);
        }
        if (idUsuario != null) {
            constructor.claim("idUsuario", idUsuario);
        }

        return constructor.signWith(clave).compact();
    }

    public String generarServicio() {
        return generar("auth-servicio", "SERVICIO", null, null, EXPIRACION_SERVICIO);
    }

    public Claims leer(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .requireIssuer(emisor)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getExpiracionSegundos() {
        return expiracionSegundos;
    }
}
