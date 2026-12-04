package cl.duoc.clorocontrol.actions.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import cl.duoc.clorocontrol.actions.dto.CorrectiveActionRequest;

@Entity
@Table(name = "corrective_actions", uniqueConstraints = @UniqueConstraint(
    name = "uk_actions_client_id", columnNames = "client_id"),
    indexes = @Index(name = "idx_actions_measurement_client_id", columnList = "measurement_client_id"))
public class CorrectiveActionEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "client_id", nullable = false, length = 100) private String clientId;
    // Referencia distribuida: se guarda el UUID lógico, no una FK a otra base de datos.
    @Column(name = "measurement_client_id", nullable = false, length = 100) private String measurementClientId;
    @Column(name = "farm", length = 100) private String farm;
    @Column(name = "verification_measurement_client_id", length = 100) private String verificationMeasurementClientId;
    @Column(nullable = false, length = 500) private String description;
    @Column(nullable = false, length = 150) private String responsible;
    @Column(name = "created_at", nullable = false) private Long createdAt;
    @Column(name = "verified_ppm", nullable = false, precision = 10, scale = 3) private BigDecimal verifiedPpm;
    @Column(name = "evidence_source", nullable = false, length = 100) private String evidenceSource;
    @Column(name = "evidence_available", nullable = false) private Boolean evidenceAvailable;
    @Column(nullable = false, length = 40) private String status;
    @Column(name = "validated_by", length = 150) private String validatedBy;
    @Column(name = "received_at", nullable = false) private Long receivedAt;
    @Column(name = "updated_at") private Long updatedAt;

    protected CorrectiveActionEntity() {}
    public CorrectiveActionEntity(CorrectiveActionRequest request, long receivedAt) {
        this.clientId = request.clientId();
        apply(request);
        this.receivedAt = receivedAt;
    }
    public void apply(CorrectiveActionRequest request) {
        this.measurementClientId = request.measurementClientId().trim();
        if (request.farm() != null) this.farm = request.farm().trim();
        this.verificationMeasurementClientId = request.verificationMeasurementClientId();
        this.description = request.description().trim();
        this.responsible = request.responsible().trim();
        this.createdAt = request.createdAt();
        this.verifiedPpm = request.verifiedPpm();
        this.evidenceSource = request.evidenceSource().trim();
        this.evidenceAvailable = request.evidenceAvailable() != null && request.evidenceAvailable();
        this.status = request.status() == null || request.status().isBlank()
            ? "PENDIENTE_VALIDACION" : request.status().trim();
        this.validatedBy = request.validatedBy();
        this.updatedAt = System.currentTimeMillis();
    }
    public Long getId() { return id; }
    public String getClientId() { return clientId; }
    public String getMeasurementClientId() { return measurementClientId; }
    public String getFarm() { return farm; }
    public void setFarm(String farm) { this.farm = farm == null ? null : farm.trim(); }
    public void markValidated(String email) { this.status = "VALIDADA"; this.validatedBy = email; this.updatedAt = System.currentTimeMillis(); }
    public String getVerificationMeasurementClientId() { return verificationMeasurementClientId; }
    public String getDescription() { return description; }
    public String getResponsible() { return responsible; }
    public Long getCreatedAt() { return createdAt; }
    public BigDecimal getVerifiedPpm() { return verifiedPpm; }
    public String getEvidenceSource() { return evidenceSource; }
    public Boolean getEvidenceAvailable() { return evidenceAvailable; }
    public String getStatus() { return status; }
    public String getValidatedBy() { return validatedBy; }
    public Long getReceivedAt() { return receivedAt; }
    public Long getUpdatedAt() { return updatedAt; }
}
