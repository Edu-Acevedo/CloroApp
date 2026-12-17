package cl.duoc.clorocontrol.measurements.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Valida tokens emitidos por User Service usando el mismo secreto HS512. */
@Service
public class JwtService {
    private final SecretKey signingKey;

    public JwtService(@Value("${security.jwt.secret}") String secret) {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 64) {
            throw new IllegalArgumentException("JWT_SECRET debe tener al menos 64 bytes para HS512.");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public AuthenticatedUser authenticate(String token) {
        Claims claims = Jwts.parser().verifyWith(signingKey).build()
                .parseSignedClaims(token).getPayload();

        String email = claims.getSubject();
        String role = claims.get("role", String.class);
        Object farmsClaim = claims.get("assignedFarms");
        if (email == null || email.isBlank() || role == null
                || !(farmsClaim instanceof Collection<?> farmsValues)) {
            throw new JwtException("El token no contiene identidad, rol o granjas asignadas.");
        }
        if (!Set.of("OPERARIO", "SUPERVISOR", "JEFATURA", "AUDITOR").contains(role)) {
            throw new JwtException("El token contiene un rol no reconocido.");
        }

        Set<String> farms = new LinkedHashSet<>();
        for (Object value : farmsValues) {
            if (!(value instanceof String farm) || farm.isBlank()) {
                throw new JwtException("El token contiene una asignación de granja inválida.");
            }
            farms.add(farm);
        }
        if (farms.isEmpty()) {
            throw new JwtException("El usuario no tiene granjas asignadas.");
        }
        return new AuthenticatedUser(email.trim().toLowerCase(), role, Set.copyOf(farms));
    }
}
