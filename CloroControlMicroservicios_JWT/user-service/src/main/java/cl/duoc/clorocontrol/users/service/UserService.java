package cl.duoc.clorocontrol.users.service;

import cl.duoc.clorocontrol.users.dto.CreateUserRequest;
import cl.duoc.clorocontrol.users.dto.UpdateUserRequest;
import cl.duoc.clorocontrol.users.dto.UserResponse;
import cl.duoc.clorocontrol.users.entity.UserEntity;
import cl.duoc.clorocontrol.users.exception.DuplicateResourceException;
import cl.duoc.clorocontrol.users.exception.ResourceNotFoundException;
import cl.duoc.clorocontrol.users.repository.UserRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream().map(UserResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) { return UserResponse.from(findEntity(id)); }

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        String email = normalize(request.email());
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Ya existe una cuenta con ese correo.");
        }
        UserEntity user = new UserEntity(email, passwordEncoder.encode(request.password()),
                request.role(), request.assignedFarms());
        return UserResponse.from(repository.save(user));
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        UserEntity user = findEntity(id);
        String email = normalize(request.email());
        repository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> { throw new DuplicateResourceException("Ese correo ya pertenece a otro usuario."); });
        user.updateProfile(email, request.role(), request.assignedFarms(), request.active());
        if (request.password() != null && !request.password().isBlank()) {
            user.changePassword(passwordEncoder.encode(request.password()));
        }
        return UserResponse.from(repository.save(user));
    }

    @Transactional
    public void delete(Long id) {
        UserEntity user = findEntity(id);
        repository.delete(user);
    }

    @Transactional(readOnly = true)
    public UserResponse findByEmail(String email) {
        UserEntity user = repository.findByEmailIgnoreCase(normalize(email))
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario autenticado."));
        return UserResponse.from(user);
    }

    private UserEntity findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con ID " + id + "."));
    }

    private String normalize(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}
