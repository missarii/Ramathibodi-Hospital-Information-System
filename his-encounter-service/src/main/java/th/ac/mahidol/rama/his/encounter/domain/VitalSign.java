package th.ac.mahidol.rama.his.encounter.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Vital signs recorded during an encounter.
 */
@Entity
@Table(name = "vital_signs")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class VitalSign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encounter_id", nullable = false)
    private Encounter encounter;

    @Column(name = "recorded_at")
    private Instant recordedAt;

    @Column(name = "recorded_by", length = 50)
    private String recordedBy;

    @Column(name = "temperature", precision = 4, scale = 1)
    private BigDecimal temperature; // Celsius

    @Column(name = "pulse_rate")
    private Integer pulseRate; // bpm

    @Column(name = "respiratory_rate")
    private Integer respiratoryRate; // breaths/min

    @Column(name = "blood_pressure_systolic")
    private Integer bloodPressureSystolic; // mmHg

    @Column(name = "blood_pressure_diastolic")
    private Integer bloodPressureDiastolic; // mmHg

    @Column(name = "oxygen_saturation", precision = 4, scale = 1)
    private BigDecimal oxygenSaturation; // SpO2 %

    @Column(name = "weight", precision = 5, scale = 1)
    private BigDecimal weight; // kg

    @Column(name = "height", precision = 5, scale = 1)
    private BigDecimal height; // cm

    @Column(name = "bmi", precision = 4, scale = 1)
    private BigDecimal bmi;

    @Column(name = "pain_score")
    private Integer painScore; // 0–10

    @Column(length = 500)
    private String notes;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
