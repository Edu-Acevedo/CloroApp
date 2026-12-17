package cl.duoc.clorocontrol.measurements.security;

import static org.junit.jupiter.api.Assertions.*;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;

class JwtServiceTest {
    private static final String SECRET = "CloroControlLocalDevelopmentSecretKey-ChangeBeforeProduction-2026";

    @Test
    void aceptaTokenValidoConRolYGranjas() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder().subject("operario@demo.cl")
                .claim("role", "OPERARIO")
                .claim("assignedFarms", List.of("Granja Norte"))
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(key).compact();

        AuthenticatedUser user = new JwtService(SECRET).authenticate(token);
        assertEquals("operario@demo.cl", user.email());
        assertEquals("OPERARIO", user.role());
        assertTrue(user.canAccessFarm("Granja Norte"));
        assertFalse(user.canAccessFarm("Granja Sur"));
    }

    @Test
    void aceptaTokenAuditorYConservaElAlcanceDeGranjas() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder().subject("auditor02@demo.cl")
                .claim("role", "AUDITOR")
                .claim("assignedFarms", List.of("Granja Norte"))
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(key).compact();

        AuthenticatedUser user = new JwtService(SECRET).authenticate(token);
        assertTrue(user.isAuditor());
        assertFalse(user.canRegister());
        assertTrue(user.canAccessFarm("Granja Norte"));
        assertFalse(user.canAccessFarm("Granja Sur"));
    }

    @Test
    void rechazaTokenSinGranjas() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder().subject("operario@demo.cl")
                .claim("role", "OPERARIO")
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(key).compact();
        assertThrows(RuntimeException.class, () -> new JwtService(SECRET).authenticate(token));
    }
}
