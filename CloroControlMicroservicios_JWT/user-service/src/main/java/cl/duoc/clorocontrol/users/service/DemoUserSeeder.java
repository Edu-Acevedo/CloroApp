package cl.duoc.clorocontrol.users.service;

import cl.duoc.clorocontrol.users.entity.UserEntity;
import cl.duoc.clorocontrol.users.entity.UserRole;
import cl.duoc.clorocontrol.users.repository.UserRepository;
import java.util.List;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Crea las 20 cuentas ficticias exactamente con los correos, roles y granjas de DemoAccounts en Android. */
@Component
public class DemoUserSeeder implements CommandLineRunner {
    private static final String DEMO_PASSWORD = "Demo123";
    private static final Set<String> ALL_FARMS = Set.of("Granja Norte", "Granja Central", "Granja Sur");
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public DemoUserSeeder(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seed("operario@demo.cl", UserRole.OPERARIO, ALL_FARMS);
        seed("operario02@demo.cl", UserRole.OPERARIO, ALL_FARMS);
        seed("operario03@demo.cl", UserRole.OPERARIO, Set.of("Granja Norte"));
        seed("operario04@demo.cl", UserRole.OPERARIO, Set.of("Granja Sur"));
        seed("operario05@demo.cl", UserRole.OPERARIO, Set.of("Granja Central"));

        seed("supervisor@demo.cl", UserRole.SUPERVISOR, ALL_FARMS);
        seed("supervisor02@demo.cl", UserRole.SUPERVISOR, Set.of("Granja Central"));
        seed("supervisor03@demo.cl", UserRole.SUPERVISOR, Set.of("Granja Sur"));
        seed("supervisor04@demo.cl", UserRole.SUPERVISOR, Set.of("Granja Norte"));
        seed("supervisor05@demo.cl", UserRole.SUPERVISOR, Set.of("Granja Central", "Granja Sur"));

        seed("jefatura@demo.cl", UserRole.JEFATURA, ALL_FARMS);
        seed("jefatura02@demo.cl", UserRole.JEFATURA, ALL_FARMS);
        seed("jefatura03@demo.cl", UserRole.JEFATURA, ALL_FARMS);
        seed("jefatura04@demo.cl", UserRole.JEFATURA, ALL_FARMS);
        seed("jefatura05@demo.cl", UserRole.JEFATURA, ALL_FARMS);

        seed("auditor@demo.cl", UserRole.AUDITOR, ALL_FARMS);
        seed("auditor02@demo.cl", UserRole.AUDITOR, Set.of("Granja Norte"));
        seed("auditor03@demo.cl", UserRole.AUDITOR, Set.of("Granja Central"));
        seed("auditor04@demo.cl", UserRole.AUDITOR, Set.of("Granja Sur"));
        seed("auditor05@demo.cl", UserRole.AUDITOR, ALL_FARMS);
    }

    private void seed(String email, UserRole role, Set<String> farms) {
        if (!repository.existsByEmailIgnoreCase(email)) {
            repository.save(new UserEntity(email, passwordEncoder.encode(DEMO_PASSWORD), role, farms));
        }
    }
}
