package cl.duoc.clorocontrol.measurements.service;

import cl.duoc.clorocontrol.measurements.dto.MeasurementRequest;
import cl.duoc.clorocontrol.measurements.entity.MeasurementEntity;
import cl.duoc.clorocontrol.measurements.exception.ForbiddenOperationException;
import cl.duoc.clorocontrol.measurements.exception.ResourceNotFoundException;
import cl.duoc.clorocontrol.measurements.repository.MeasurementRepository;
import cl.duoc.clorocontrol.measurements.security.AuthenticatedUser;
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
class MeasurementServiceTest {
    @Mock MeasurementRepository repository;
    @InjectMocks MeasurementService service;

    private AuthenticatedUser operator() {
        return new AuthenticatedUser("operario@test.cl", "OPERARIO", Set.of("Granja Norte"));
    }
    private AuthenticatedUser supervisor() {
        return new AuthenticatedUser("supervisor@test.cl", "SUPERVISOR", Set.of("Granja Norte"));
    }
    private AuthenticatedUser manager() {
        return new AuthenticatedUser("jefatura@test.cl", "JEFATURA", Set.of("Granja Norte", "Granja Sur"));
    }
    private MeasurementRequest sample() {
        return new MeasurementRequest("test-client-1", "Granja Norte", "Galpón 1", "P1",
                "Entrada", new BigDecimal("3.50"), 1764700000000L, "NORMAL", "operario@test.cl");
    }

    @Test void createNewMeasurement() {
        when(repository.findByClientId("test-client-1")).thenReturn(Optional.empty());
        when(repository.save(any(MeasurementEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        var result = service.create(sample(), operator());
        assertTrue(result.created());
        assertEquals("test-client-1", result.entity().getClientId());
        verify(repository).save(any(MeasurementEntity.class));
    }

    @Test void duplicateClientIdDoesNotInsertAgain() {
        MeasurementEntity existing = new MeasurementEntity(sample(), 1764700000000L);
        when(repository.findByClientId("test-client-1")).thenReturn(Optional.of(existing));
        var result = service.create(sample(), operator());
        assertFalse(result.created());
        verify(repository, never()).save(any());
    }

    @Test void jefaturaCannotCreateMeasurement() {
        assertThrows(ForbiddenOperationException.class, () -> service.create(sample(), manager()));
        verifyNoInteractions(repository);
    }

    private AuthenticatedUser auditor() {
        return new AuthenticatedUser("auditor@test.cl", "AUDITOR", Set.of("Granja Norte"));
    }

    @Test void auditorCanReadMeasurementInAssignedFarm() {
        MeasurementEntity existing = new MeasurementEntity(sample(), 1764700000000L);
        when(repository.findByClientId("test-client-1")).thenReturn(Optional.of(existing));

        assertSame(existing, service.findByClientId("test-client-1", auditor()));
    }

    @Test void auditorCannotReadMeasurementOutsideAssignedFarms() {
        MeasurementRequest otherFarm = new MeasurementRequest("out-of-scope", "Granja Sur", "Galpón 1", "P1",
                "Entrada", new BigDecimal("3.50"), 1764700000000L, "NORMAL", "operario@test.cl");
        MeasurementEntity existing = new MeasurementEntity(otherFarm, 1764700000000L);
        when(repository.findByClientId("out-of-scope")).thenReturn(Optional.of(existing));

        assertThrows(ForbiddenOperationException.class,
                () -> service.findByClientId("out-of-scope", auditor()));
    }

    @Test void auditorCannotCreateMeasurement() {
        assertThrows(ForbiddenOperationException.class, () -> service.create(sample(), auditor()));
        verifyNoInteractions(repository);
    }

    @Test void auditorCannotUpdateMeasurement() {
        MeasurementEntity existing = new MeasurementEntity(sample(), 1764700000000L);
        when(repository.findByClientId("test-client-1")).thenReturn(Optional.of(existing));

        assertThrows(ForbiddenOperationException.class, () -> service.update("test-client-1", sample(), auditor()));
        verify(repository, never()).save(any());
    }

    @Test void auditorCannotDeleteMeasurement() {
        MeasurementEntity existing = new MeasurementEntity(sample(), 1764700000000L);
        when(repository.findByClientId("test-client-1")).thenReturn(Optional.of(existing));

        assertThrows(ForbiddenOperationException.class, () -> service.delete("test-client-1", auditor()));
        verify(repository, never()).delete(any(MeasurementEntity.class));
    }

    @Test void operatorCannotCreateInUnassignedFarm() {
        MeasurementRequest otherFarm = new MeasurementRequest("other", "Granja Sur", "Galpón 1", "P1",
                "Entrada", new BigDecimal("3.50"), 1764700000000L, "NORMAL", "operario@test.cl");
        assertThrows(ForbiddenOperationException.class, () -> service.create(otherFarm, operator()));
        verifyNoInteractions(repository);
    }

    @Test void operatorCannotSpoofCreatedBy() {
        MeasurementRequest forged = new MeasurementRequest("other", "Granja Norte", "Galpón 1", "P1",
                "Entrada", new BigDecimal("3.50"), 1764700000000L, "NORMAL", "otra-persona@test.cl");
        assertThrows(ForbiddenOperationException.class, () -> service.create(forged, operator()));
    }

    @Test void supervisorCanCreateInAssignedFarm() {
        MeasurementRequest request = new MeasurementRequest("supervisor-measurement", "Granja Norte", "Galpón 1", "P1",
                "Entrada", new BigDecimal("3.50"), 1764700000000L, "NORMAL", "supervisor@test.cl");
        when(repository.findByClientId("supervisor-measurement")).thenReturn(Optional.empty());
        when(repository.save(any(MeasurementEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        assertTrue(service.create(request, supervisor()).created());
    }

    @Test void updateRequiresMatchingClientId() {
        assertThrows(IllegalArgumentException.class, () -> service.update("other-id", sample(), operator()));
    }

    @Test void missingMeasurementThrowsNotFound() {
        when(repository.findByClientId("missing")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findByClientId("missing", operator()));
    }
}
