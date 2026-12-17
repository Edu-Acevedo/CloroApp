package cl.duoc.clorocontrol.actions.dto;

import cl.duoc.clorocontrol.actions.entity.CorrectiveActionEntity;
import java.math.BigDecimal;

public record CorrectiveActionResponse(Long id, String clientId, String measurementClientId, String farm,
    String verificationMeasurementClientId, String description, String responsible,
    Long createdAt, BigDecimal verifiedPpm, String evidenceSource, Boolean evidenceAvailable,
    String status, String validatedBy, Long receivedAt, Long updatedAt) {
    public static CorrectiveActionResponse from(CorrectiveActionEntity entity) {
        return new CorrectiveActionResponse(entity.getId(), entity.getClientId(),
            entity.getMeasurementClientId(), entity.getFarm(), entity.getVerificationMeasurementClientId(),
            entity.getDescription(), entity.getResponsible(), entity.getCreatedAt(),
            entity.getVerifiedPpm(), entity.getEvidenceSource(), entity.getEvidenceAvailable(),
            entity.getStatus(), entity.getValidatedBy(), entity.getReceivedAt(), entity.getUpdatedAt());
    }
}
