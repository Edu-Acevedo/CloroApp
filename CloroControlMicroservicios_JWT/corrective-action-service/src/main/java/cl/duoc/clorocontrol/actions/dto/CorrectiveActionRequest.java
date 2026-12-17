package cl.duoc.clorocontrol.actions.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CorrectiveActionRequest(
    @NotBlank @Size(max = 100) String clientId,
    @NotBlank @Size(max = 100) String measurementClientId,
    @Size(max = 100) String verificationMeasurementClientId,
    @NotBlank @Size(min = 8, max = 500) String description,
    @NotBlank @Size(max = 150) String responsible,
    @NotNull Long createdAt,
    @NotNull @DecimalMin("0.0") BigDecimal verifiedPpm,
    @NotBlank @Size(max = 100) String evidenceSource,
    Boolean evidenceAvailable,
    @Size(max = 40) String status,
    @Size(max = 150) String validatedBy,
    @NotBlank @Size(max = 100) String farm
) {}
