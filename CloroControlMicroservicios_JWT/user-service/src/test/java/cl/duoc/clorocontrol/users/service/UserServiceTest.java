package cl.duoc.clorocontrol.users.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cl.duoc.clorocontrol.users.dto.CreateUserRequest;
import cl.duoc.clorocontrol.users.dto.UserResponse;
import cl.duoc.clorocontrol.users.entity.UserRole;
import cl.duoc.clorocontrol.users.exception.DuplicateResourceException;
import cl.duoc.clorocontrol.users.repository.UserRepository;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class UserServiceTest {
    private UserRepository repository;
    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        repository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        userService = new UserService(repository, passwordEncoder);
    }

    @Test
    void noPermiteCrearCorreosDuplicados() {
        when(repository.existsByEmailIgnoreCase("operario@demo.cl")).thenReturn(true);
        CreateUserRequest request = new CreateUserRequest("Operario@demo.cl", "Demo123",
                UserRole.OPERARIO, Set.of("Granja Norte"));
        assertThrows(DuplicateResourceException.class, () -> userService.create(request));
    }
}
