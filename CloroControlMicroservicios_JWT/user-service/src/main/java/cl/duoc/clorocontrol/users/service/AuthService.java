package cl.duoc.clorocontrol.users.service;

import cl.duoc.clorocontrol.users.dto.AuthResponse;
import cl.duoc.clorocontrol.users.dto.LoginRequest;
import cl.duoc.clorocontrol.users.dto.UserResponse;
import cl.duoc.clorocontrol.users.entity.UserEntity;
import cl.duoc.clorocontrol.users.exception.InvalidCredentialsException;
import cl.duoc.clorocontrol.users.repository.UserRepository;
import cl.duoc.clorocontrol.users.security.JwtService;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository repository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        UserEntity user = repository.findByEmailIgnoreCase(email)
                .orElseThrow(InvalidCredentialsException::new);
        if (!user.isActive() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        String token = jwtService.generateToken(user);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationSeconds(), UserResponse.from(user));
    }
}
