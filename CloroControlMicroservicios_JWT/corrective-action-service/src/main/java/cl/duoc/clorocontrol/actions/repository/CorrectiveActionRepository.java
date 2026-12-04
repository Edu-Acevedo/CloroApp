package cl.duoc.clorocontrol.actions.repository;
import cl.duoc.clorocontrol.actions.entity.CorrectiveActionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CorrectiveActionRepository extends JpaRepository<CorrectiveActionEntity, Long> {
    Optional<CorrectiveActionEntity> findByClientId(String clientId);
}
