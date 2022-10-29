package th.ac.mahidol.rama.his.patient.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Patient allergy record – part of the Patient aggregate.
 * Critical for CPOE drug interaction and allergy alert system.
 */
@Entity
@Table(name = "patient_allergies")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class PatientAllergy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(nullable = false, length = 50)
    private String allergenCode;

    @Column(nullable = false, length = 200)
    private String allergenName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AllergenType allergenType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AllergySeverity severity;

    @Column(length = 500)
    private String reaction; // Description of allergic reaction

    @Column(name = "recorded_by", length = 50)
    private String recordedBy;

    @Column(name = "verified_by", length = 50)
    private String verifiedBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private boolean active = true;

    public enum AllergenType { DRUG, FOOD, ENVIRONMENTAL, LATEX, OTHER }
    public enum AllergySeverity { MILD, MODERATE, SEVERE, LIFE_THREATENING }
}
