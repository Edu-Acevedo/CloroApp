package cl.duoc.clorocontrol.measurements.service;

import cl.duoc.clorocontrol.measurements.dto.MeasurementRequest;
import cl.duoc.clorocontrol.measurements.entity.MeasurementEntity;
import cl.duoc.clorocontrol.measurements.exception.ForbiddenOperationException;
import cl.duoc.clorocontrol.measurements.exception.ResourceNotFoundException;
import cl.duoc.clorocontrol.measurements.repository.MeasurementRepository;
import cl.duoc.clorocontrol.measurements.security.AuthenticatedUser;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;

@Service
public class MeasurementService {
    private final MeasurementRepository repository;

    public MeasurementService(MeasurementRepository repository) { this.repository = repository; }

    /** Jefatura consulta todas las granjas; los demás roles solo las asignadas en el JWT. */
    @Transactional(readOnly = true)
    public List<MeasurementEntity> findAll(AuthenticatedUser user) {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "receivedAt")).stream()
                .filter(item -> user.canAccessFarm(item.getFarm()))
                .toList();
    }

    @Transactional(readOnly = true)
    public MeasurementEntity findByClientId(String clientId, AuthenticatedUser user) {
        MeasurementEntity entity = findByClientIdInternal(clientId);
        assertFarmAccess(entity, user);
        return entity;
    }

    @Transactional
    public CreateResult create(MeasurementRequest request, AuthenticatedUser user) {
        assertCanRegister(user);
        assertFarmAccess(request.farm(), user);
        if (!sameEmail(request.createdBy(), user.email())) {
            throw new ForbiddenOperationException("createdBy debe coincidir con el usuario autenticado.");
        }

        var existing = repository.findByClientId(request.clientId());
        if (existing.isPresent()) {
            MeasurementEntity entity = existing.get();
            assertFarmAccess(entity, user);
            if (!user.isSupervisor() && !sameEmail(entity.getCreatedBy(), user.email())) {
                throw new ForbiddenOperationException("No puedes reutilizar el clientId de otro usuario.");
            }
            return new CreateResult(entity, false);
        }
        return new CreateResult(repository.save(new MeasurementEntity(request, System.currentTimeMillis())), true);
    }

    @Transactional
    public MeasurementEntity update(String clientId, MeasurementRequest request, AuthenticatedUser user) {
        if (!clientId.equals(request.clientId())) {
            throw new IllegalArgumentException("El clientId de la URL debe coincidir con el cuerpo.");
        }
        MeasurementEntity entity = findByClientIdInternal(clientId);
        assertCanManage(entity, user);
        if (!entity.getFarm().equals(request.farm())) {
            throw new ForbiddenOperationException("No se puede mover una medición a otra granja mediante PUT.");
        }
        if (!sameEmail(entity.getCreatedBy(), request.createdBy())) {
            throw new ForbiddenOperationException("No se puede cambiar el propietario original de la medición.");
        }
        entity.apply(request);
        return repository.save(entity);
    }

    @Transactional
    public void delete(String clientId, AuthenticatedUser user) {
        MeasurementEntity entity = findByClientIdInternal(clientId);
        assertCanManage(entity, user);
        repository.delete(entity);
    }

    private MeasurementEntity findByClientIdInternal(String clientId) {
        return repository.findByClientId(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la medición " + clientId));
    }

    private void assertCanRegister(AuthenticatedUser user) {
        if (!user.canRegister()) {
            throw new ForbiddenOperationException(user.isAuditor()
                    ? "Auditor tiene permisos de consulta, no de registro."
                    : "Jefatura tiene permisos de consulta, no de registro.");
        }
    }

    private void assertCanManage(MeasurementEntity entity, AuthenticatedUser user) {
        assertFarmAccess(entity, user);
        if (user.isSupervisor()) return;
        if (user.isOperario() && sameEmail(entity.getCreatedBy(), user.email())) return;
        if (user.isAuditor()) {
            throw new ForbiddenOperationException("Auditor tiene permisos de consulta, no de modificación.");
        }
        throw new ForbiddenOperationException("Solo el creador o un supervisor de la granja puede modificar esta medición.");
    }

    private void assertFarmAccess(MeasurementEntity entity, AuthenticatedUser user) {
        assertFarmAccess(entity.getFarm(), user);
    }

    private void assertFarmAccess(String farm, AuthenticatedUser user) {
        if (!user.canAccessFarm(farm)) {
            throw new ForbiddenOperationException("No tienes acceso a la granja " + farm + ".");
        }
    }

    private boolean sameEmail(String left, String right) {
        return left != null && right != null
                && left.trim().toLowerCase(Locale.ROOT).equals(right.trim().toLowerCase(Locale.ROOT));
    }

    public record CreateResult(MeasurementEntity entity, boolean created) {}
}
