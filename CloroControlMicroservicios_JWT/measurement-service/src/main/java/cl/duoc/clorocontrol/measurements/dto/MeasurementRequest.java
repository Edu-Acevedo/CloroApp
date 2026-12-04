package cl.duoc.clorocontrol.measurements.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
    
public record MeasurementRequest(
    @NotBlank @Size(max = 100) String clientId,
    @NotBlank @Size(max = 100) String farm,
    @NotBlank @Size(max = 100) String shed,
    @NotBlank @Size(max = 50) String pointCode,
    @NotBlank @Size(max = 150) String location,
    @NotNull @DecimalMin("0.0") BigDecimal chlorinePpm,
    @NotNull Long measuredAt,
    @NotBlank @Size(max = 30) String status,
    @NotBlank @Size(max = 150) String createdBy
) {}
