package cl.duoc.clorocontrol.actions.service;

import cl.duoc.clorocontrol.actions.dto.CorrectiveActionRequest;
import cl.duoc.clorocontrol.actions.entity.CorrectiveActionEntity;
import cl.duoc.clorocontrol.actions.exception.ForbiddenOperationException;
import cl.duoc.clorocontrol.actions.exception.ResourceNotFoundException;
import cl.duoc.clorocontrol.actions.repository.CorrectiveActionRepository;
import cl.duoc.clorocontrol.actions.security.AuthenticatedUser;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;

@Service
public class CorrectiveActionService {
    private final CorrectiveActionRepository repository;

    public CorrectiveActionService(CorrectiveActionRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<CorrectiveActionEntity> findAll(AuthenticatedUser user) {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "receivedAt")).stream()
                .filter(action -> user.isJefatura() || user.canAccessFarm(action.getFarm()))
                .toList();
    }

    @Transactional(readOnly = true)
    public CorrectiveActionEntity findByClientId(String clientId, AuthenticatedUser user) {
        CorrectiveActionEntity entity = findByClientIdInternal(clientId);
        assertFarmAccess(entity, user);
        return entity;
    }

    @Transactional
    public CreateResult create(CorrectiveActionRequest request, AuthenticatedUser user) {
        assertCanRegister(user);
        assertFarmAccess(request.farm(), user);
        if (!sameEmail(request.responsible(), user.email())) {
            throw new ForbiddenOperationException("responsible debe coincidir con el usuario autenticado.");
        }
        if (!"PENDIENTE_VALIDACION".equals(request.status()) || request.validatedBy() != null) {
            throw new ForbiddenOperationException("Una acción nueva debe quedar pendiente de validación.");
        }

        var existing = repository.findByClientId(request.clientId());
        if (existing.isPresent()) {
            CorrectiveActionEntity entity = existing.get();
            assertFarmAccess(entity, user);
            if (!sameEmail(entity.getResponsible(), user.email()) || !same(entity.getFarm(), request.farm())) {
                throw new ForbiddenOperationException("No puedes reutilizar el clientId de otra acción.");
            }
            return new CreateResult(entity, false);
        }
        return new CreateResult(repository.save(new CorrectiveActionEntity(request,
                System.currentTimeMillis())), true);
    }

    @Transactional
    public CorrectiveActionEntity update(String clientId, CorrectiveActionRequest request, AuthenticatedUser user) {
        if (!clientId.equals(request.clientId())) {
            throw new IllegalArgumentException("El clientId de la URL debe coincidir con el cuerpo.");
        }
        CorrectiveActionEntity entity = findByClientIdInternal(clientId);
        assertFarmAccess(entity, user);
        if (!same(entity.getFarm(), request.farm())
                || !same(entity.getMeasurementClientId(), request.measurementClientId())
                || !same(entity.getVerificationMeasurementClientId(), request.verificationMeasurementClientId())
                || !same(entity.getResponsible(), request.responsible())) {
            throw new ForbiddenOperationException("No se puede cambiar la granja, medición asociada o responsable de una acción.");
        }

        if (user.isSupervisor()) {
            if (!"PENDIENTE_VALIDACION".equals(entity.getStatus())) {
                throw new ForbiddenOperationException("Solo se pueden validar acciones pendientes.");
            }
            if (!"VALIDADA".equals(request.status()) || !sameEmail(request.validatedBy(), user.email())) {
                throw new ForbiddenOperationException("Solo un supervisor puede marcar la acción como VALIDADA e identificarse en validatedBy.");
            }
            entity.markValidated(user.email());
            return repository.save(entity);
        }

        if (user.isOperario()) {
            if (!sameEmail(entity.getResponsible(), user.email())) {
                throw new ForbiddenOperationException("Un operario solo puede modificar sus propias acciones.");
            }
            if (!"PENDIENTE_VALIDACION".equals(entity.getStatus())
                    || !"PENDIENTE_VALIDACION".equals(request.status())
                    || request.validatedBy() != null) {
                throw new ForbiddenOperationException("Un operario no puede validar ni modificar una acción ya validada.");
            }
            entity.apply(request);
            return repository.save(entity);
        }

        throw new ForbiddenOperationException(user.isAuditor()
                ? "Auditor tiene permisos de consulta, no de modificación."
                : "Jefatura tiene permisos de consulta, no de modificación.");
    }

    @Transactional
    public void delete(String clientId, AuthenticatedUser user) {
        CorrectiveActionEntity entity = findByClientIdInternal(clientId);
        assertFarmAccess(entity, user);
        if (!"PENDIENTE_VALIDACION".equals(entity.getStatus())) {
            throw new ForbiddenOperationException("No se puede eliminar una acción que ya fue validada.");
        }
        if (user.isOperario() && sameEmail(entity.getResponsible(), user.email())) {
            repository.delete(entity);
            return;
        }
        if (user.isSupervisor()) {
            repository.delete(entity);
            return;
        }
        if (user.isAuditor()) {
            throw new ForbiddenOperationException("Auditor tiene permisos de consulta, no de eliminación.");
        }
        throw new ForbiddenOperationException("Solo el responsable o un supervisor de la granja puede eliminar una acción pendiente.");
    }

    private CorrectiveActionEntity findByClientIdInternal(String clientId) {
        return repository.findByClientId(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la acción correctiva " + clientId));
    }

    private void assertCanRegister(AuthenticatedUser user) {
        if (!user.canRegister()) {
            throw new ForbiddenOperationException(user.isAuditor()
                    ? "Auditor tiene permisos de consulta, no de registro."
                    : "Jefatura tiene permisos de consulta, no de registro.");
        }
    }

    private void assertFarmAccess(CorrectiveActionEntity entity, AuthenticatedUser user) {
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

    private boolean same(String left, String right) {
        return left != null && right != null && left.trim().equals(right.trim());
    }

    public record CreateResult(CorrectiveActionEntity entity, boolean created) {}
}
