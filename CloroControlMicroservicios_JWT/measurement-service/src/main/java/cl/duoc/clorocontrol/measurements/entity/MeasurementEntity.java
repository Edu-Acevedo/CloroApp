package cl.duoc.clorocontrol.measurements.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
    import cl.duoc.clorocontrol.measurements.dto.MeasurementRequest;

@Entity
@Table(name = "measurements", uniqueConstraints = @UniqueConstraint(
    name = "uk_measurements_client_id", columnNames = "client_id"))
public class MeasurementEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "client_id", nullable = false, length = 100)
    private String clientId;
    @Column(nullable = false, length = 100) private String farm;
    @Column(nullable = false, length = 100) private String shed;
    @Column(name = "point_code", nullable = false, length = 50) private String pointCode;
    @Column(nullable = false, length = 150) private String location;
    @Column(name = "chlorine_ppm", nullable = false, precision = 10, scale = 3) private BigDecimal chlorinePpm;
    @Column(name = "measured_at", nullable = false) private Long measuredAt;
    @Column(nullable = false, length = 30) private String status;
    @Column(name = "created_by", nullable = false, length = 150) private String createdBy;
    @Column(name = "received_at", nullable = false) private Long receivedAt;
    @Column(name = "updated_at") private Long updatedAt;

    protected MeasurementEntity() {}

    public MeasurementEntity(MeasurementRequest data, long receivedAt) {
        this.clientId = data.clientId();
        apply(data);
        this.receivedAt = receivedAt;
    }

    public void apply(MeasurementRequest data) {
        this.farm = data.farm().trim();
        this.shed = data.shed().trim();
        this.pointCode = data.pointCode().trim();
        this.location = data.location().trim();
        this.chlorinePpm = data.chlorinePpm();
        this.measuredAt = data.measuredAt();
        this.status = data.status().trim();
        this.createdBy = data.createdBy().trim();
        this.updatedAt = System.currentTimeMillis();
    }

    public Long getId() { return id; }
    public String getClientId() { return clientId; }
    public String getFarm() { return farm; }
    public String getShed() { return shed; }
    public String getPointCode() { return pointCode; }
    public String getLocation() { return location; }
    public BigDecimal getChlorinePpm() { return chlorinePpm; }
    public Long getMeasuredAt() { return measuredAt; }
    public String getStatus() { return status; }
    public String getCreatedBy() { return createdBy; }
    public Long getReceivedAt() { return receivedAt; }
    public Long getUpdatedAt() { return updatedAt; }
}
