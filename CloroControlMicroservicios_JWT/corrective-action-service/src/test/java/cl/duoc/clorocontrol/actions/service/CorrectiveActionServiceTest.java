package cl.duoc.clorocontrol.actions.service;

import cl.duoc.clorocontrol.actions.dto.CorrectiveActionRequest;
import cl.duoc.clorocontrol.actions.entity.CorrectiveActionEntity;
import cl.duoc.clorocontrol.actions.exception.ForbiddenOperationException;
import cl.duoc.clorocontrol.actions.exception.ResourceNotFoundException;
import cl.duoc.clorocontrol.actions.repository.CorrectiveActionRepository;
import cl.duoc.clorocontrol.actions.security.AuthenticatedUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CorrectiveActionServiceTest {
    @Mock CorrectiveActionRepository repository;
    @InjectMocks CorrectiveActionService service;

    private AuthenticatedUser operator() {
        return new AuthenticatedUser("operario@test.cl", "OPERARIO", Set.of("Granja Norte"));
    }
    private AuthenticatedUser supervisor() {
        return new AuthenticatedUser("supervisor@test.cl", "SUPERVISOR", Set.of("Granja Norte"));
    }
    private AuthenticatedUser manager() {
        return new AuthenticatedUser("jefatura@test.cl", "JEFATURA", Set.of("Granja Norte", "Granja Sur"));
    }
    private CorrectiveActionRequest sample() {
        return new CorrectiveActionRequest("action-client-1", "measurement-client-1", "verify-client-1",
                "Ajuste de dosificación de cloro", "operario@test.cl", 1764700000000L,
                new BigDecimal("3.50"), "Cámara", true, "PENDIENTE_VALIDACION", null, "Granja Norte");
    }

    @Test void createNewAction() {
        when(repository.findByClientId("action-client-1")).thenReturn(Optional.empty());
        when(repository.save(any(CorrectiveActionEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        var result = service.create(sample(), operator());
        assertTrue(result.created());
        assertEquals("measurement-client-1", result.entity().getMeasurementClientId());
        assertEquals("Granja Norte", result.entity().getFarm());
        verify(repository).save(any(CorrectiveActionEntity.class));
    }

    @Test void duplicateClientIdDoesNotInsertAgain() {
        CorrectiveActionEntity existing = new CorrectiveActionEntity(sample(), 1764700000000L);
        when(repository.findByClientId("action-client-1")).thenReturn(Optional.of(existing));
        var result = service.create(sample(), operator());
        assertFalse(result.created());
        verify(repository, never()).save(any());
    }

    @Test void jefaturaCannotCreateAction() {
        assertThrows(ForbiddenOperationException.class, () -> service.create(sample(), manager()));
        verifyNoInteractions(repository);
    }

    private AuthenticatedUser auditor() {
        return new AuthenticatedUser("auditor@test.cl", "AUDITOR", Set.of("Granja Norte"));
    }

    @Test void auditorCanReadActionInAssignedFarm() {
        CorrectiveActionEntity existing = new CorrectiveActionEntity(sample(), 1764700000000L);
        when(repository.findByClientId("action-client-1")).thenReturn(Optional.of(existing));

        assertSame(existing, service.findByClientId("action-client-1", auditor()));
    }

    @Test void auditorCannotReadActionOutsideAssignedFarms() {
        CorrectiveActionRequest otherFarm = new CorrectiveActionRequest("other-farm-action", "measurement-x", null,
                "Ajuste de dosificación", "operario@test.cl", 1764700000000L,
                new BigDecimal("3.5"), "Cámara", true, "PENDIENTE_VALIDACION", null, "Granja Sur");
        CorrectiveActionEntity existing = new CorrectiveActionEntity(otherFarm, 1764700000000L);
        when(repository.findByClientId("other-farm-action")).thenReturn(Optional.of(existing));

        assertThrows(ForbiddenOperationException.class,
                () -> service.findByClientId("other-farm-action", auditor()));
    }

    @Test void auditorCannotCreateAction() {
        assertThrows(ForbiddenOperationException.class, () -> service.create(sample(), auditor()));
        verifyNoInteractions(repository);
    }

    @Test void auditorCannotUpdateAction() {
        CorrectiveActionEntity existing = new CorrectiveActionEntity(sample(), 1764700000000L);
        when(repository.findByClientId("action-client-1")).thenReturn(Optional.of(existing));

        assertThrows(ForbiddenOperationException.class,
                () -> service.update("action-client-1", sample(), auditor()));
        verify(repository, never()).save(any());
    }

    @Test void auditorCannotDeleteAction() {
        CorrectiveActionEntity existing = new CorrectiveActionEntity(sample(), 1764700000000L);
        when(repository.findByClientId("action-client-1")).thenReturn(Optional.of(existing));

        assertThrows(ForbiddenOperationException.class,
                () -> service.delete("action-client-1", auditor()));
        verify(repository, never()).delete(any(CorrectiveActionEntity.class));
    }

    @Test void operatorCannotCreateActionForUnassignedFarm() {
        CorrectiveActionRequest otherFarm = new CorrectiveActionRequest("other-action", "measurement-x", null,
                "Ajuste de dosificación", "operario@test.cl", 1764700000000L,
                new BigDecimal("3.5"), "Cámara", true, "PENDIENTE_VALIDACION", null, "Granja Sur");
        assertThrows(ForbiddenOperationException.class, () -> service.create(otherFarm, operator()));
    }

    @Test void operatorCannotCreateActionForAnotherResponsible() {
        CorrectiveActionRequest forged = new CorrectiveActionRequest("other-action", "measurement-x", null,
                "Ajuste de dosificación", "otra-persona@test.cl", 1764700000000L,
                new BigDecimal("3.5"), "Cámara", true, "PENDIENTE_VALIDACION", null, "Granja Norte");
        assertThrows(ForbiddenOperationException.class, () -> service.create(forged, operator()));
    }

    @Test void supervisorCanValidatePendingAction() {
        CorrectiveActionEntity existing = new CorrectiveActionEntity(sample(), 1764700000000L);
        when(repository.findByClientId("action-client-1")).thenReturn(Optional.of(existing));
        when(repository.save(any(CorrectiveActionEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        CorrectiveActionRequest validation = new CorrectiveActionRequest("action-client-1", "measurement-client-1",
                "verify-client-1", "Ajuste de dosificación de cloro", "operario@test.cl", 1764700000000L,
                new BigDecimal("3.50"), "Cámara", true, "VALIDADA", "supervisor@test.cl", "Granja Norte");
        var result = service.update("action-client-1", validation, supervisor());
        assertEquals("VALIDADA", result.getStatus());
        assertEquals("supervisor@test.cl", result.getValidatedBy());
    }

    @Test void operarioCannotValidateOwnAction() {
        CorrectiveActionEntity existing = new CorrectiveActionEntity(sample(), 1764700000000L);
        when(repository.findByClientId("action-client-1")).thenReturn(Optional.of(existing));
        CorrectiveActionRequest validation = new CorrectiveActionRequest("action-client-1", "measurement-client-1",
                "verify-client-1", "Ajuste de dosificación de cloro", "operario@test.cl", 1764700000000L,
                new BigDecimal("3.50"), "Cámara", true, "VALIDADA", "operario@test.cl", "Granja Norte");
        assertThrows(ForbiddenOperationException.class, () -> service.update("action-client-1", validation, operator()));
    }

    @Test void updateRequiresMatchingClientId() {
        assertThrows(IllegalArgumentException.class, () -> service.update("other-id", sample(), operator()));
    }

    @Test void missingActionThrowsNotFound() {
        when(repository.findByClientId("missing")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findByClientId("missing", operator()));
    }
}
