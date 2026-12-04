package cl.duoc.clorocontrol.measurements.dto;

import cl.duoc.clorocontrol.measurements.entity.MeasurementEntity;
import java.math.BigDecimal;

public record MeasurementResponse(Long id, String clientId, String farm, String shed,
    String pointCode, String location, BigDecimal chlorinePpm, Long measuredAt,
    String status, String createdBy, Long receivedAt, Long updatedAt) {
    public static MeasurementResponse from(MeasurementEntity entity) {
        return new MeasurementResponse(entity.getId(), entity.getClientId(), entity.getFarm(),
            entity.getShed(), entity.getPointCode(), entity.getLocation(), entity.getChlorinePpm(),
            entity.getMeasuredAt(), entity.getStatus(), entity.getCreatedBy(),
            entity.getReceivedAt(), entity.getUpdatedAt());
    }
}
