package cl.duoc.clorocontrol.measurements.repository;

import cl.duoc.clorocontrol.measurements.entity.MeasurementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MeasurementRepository extends JpaRepository<MeasurementEntity, Long> {
    Optional<MeasurementEntity> findByClientId(String clientId);
}
