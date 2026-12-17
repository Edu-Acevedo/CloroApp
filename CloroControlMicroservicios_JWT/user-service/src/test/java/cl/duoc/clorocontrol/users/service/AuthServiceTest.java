package cl.duoc.clorocontrol.users.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import cl.duoc.clorocontrol.users.dto.AuthResponse;
import cl.duoc.clorocontrol.users.dto.LoginRequest;
import cl.duoc.clorocontrol.users.entity.UserEntity;
import cl.duoc.clorocontrol.users.entity.UserRole;
import cl.duoc.clorocontrol.users.exception.InvalidCredentialsException;
import cl.duoc.clorocontrol.users.repository.UserRepository;
import cl.duoc.clorocontrol.users.security.JwtService;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.mockito.Mockito.mock;

class AuthServiceTest {
    private UserRepository repository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        repository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);
        authService = new AuthService(repository, passwordEncoder, jwtService);
    }

    @Test
    void loginCorrectoDevuelveTokenYPermisos() {
        UserEntity user = new UserEntity("operario@demo.cl", "hash", UserRole.OPERARIO,
                Set.of("Granja Norte"));
        when(repository.findByEmailIgnoreCase("operario@demo.cl")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Demo123", "hash")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("jwt-demo");
        when(jwtService.getExpirationSeconds()).thenReturn(28800L);

        AuthResponse result = authService.login(new LoginRequest("OPERARIO@DEMO.CL", "Demo123"));

        assertEquals("jwt-demo", result.token());
        assertEquals("OPERARIO", result.user().role().name());
        assertEquals(Set.of("Granja Norte"), result.user().assignedFarms());
        assertEquals(true, result.user().canRegisterMeasurements());
        assertEquals(false, result.user().canValidateActions());
    }

    @Test
    void loginAuditorDevuelvePermisosDeSoloLectura() {
        UserEntity user = new UserEntity("auditor@demo.cl", "hash", UserRole.AUDITOR,
                Set.of("Granja Norte", "Granja Central", "Granja Sur"));
        when(repository.findByEmailIgnoreCase("auditor@demo.cl")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Demo123", "hash")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("jwt-auditor");
        when(jwtService.getExpirationSeconds()).thenReturn(28800L);

        AuthResponse result = authService.login(new LoginRequest("auditor@demo.cl", "Demo123"));

        assertEquals("AUDITOR", result.user().role().name());
        assertEquals("jwt-auditor", result.token());
        assertEquals(Set.of("Granja Norte", "Granja Central", "Granja Sur"), result.user().assignedFarms());
        assertEquals(false, result.user().canRegisterMeasurements());
        assertEquals(false, result.user().canRegisterActions());
        assertEquals(false, result.user().canValidateActions());
    }

    @Test
    void loginConClaveIncorrectaEsRechazado() {
        UserEntity user = new UserEntity("operario@demo.cl", "hash", UserRole.OPERARIO,
                Set.of("Granja Norte"));
        when(repository.findByEmailIgnoreCase("operario@demo.cl")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("incorrecta", "hash")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest("operario@demo.cl", "incorrecta")));
    }
}
