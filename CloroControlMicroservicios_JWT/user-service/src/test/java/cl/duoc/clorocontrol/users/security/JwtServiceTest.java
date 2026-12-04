package cl.duoc.clorocontrol.users.security;

import static org.junit.jupiter.api.Assertions.*;

import cl.duoc.clorocontrol.users.entity.UserEntity;
import cl.duoc.clorocontrol.users.entity.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;

class JwtServiceTest {
    private static final String SECRET = "CloroControlLocalDevelopmentSecretKey-ChangeBeforeProduction-2026";

    @Test
    void tokenIncluyeRolYGranjasAsignadas() {
        JwtService service = new JwtService(SECRET, 28_800_000L);
        UserEntity user = new UserEntity("operario@demo.cl", "hash", UserRole.OPERARIO,
                Set.of("Granja Norte", "Granja Sur"));

        String token = service.generateToken(user);
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();

        assertEquals("operario@demo.cl", claims.getSubject());
        assertEquals("OPERARIO", claims.get("role", String.class));
        assertTrue(((java.util.List<?>) claims.get("assignedFarms")).contains("Granja Norte"));
        assertTrue(service.isTokenValid(token, "OPERARIO@DEMO.CL"));
    }
}
