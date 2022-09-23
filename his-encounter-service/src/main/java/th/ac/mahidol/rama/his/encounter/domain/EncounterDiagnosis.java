package th.ac.mahidol.rama.his.encounter.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * Diagnosis (ICD-10) linked to an Encounter.
 */
@Entity
@Table(name = "encounter_diagnoses")
@Getter
@Setter
@NoArgsConstructor
public class EncounterDiagnosis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encounter_id", nullable = false)
    private Encounter encounter;

    @Column(name = "icd_code", nullable = false, length = 10)
    private String icdCode;

    @Column(name = "icd_description", length = 255)
    private String icdDescription;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DiagnosisType diagnosisType;

    @Column(name = "sequence_number")
    private int sequenceNumber;

    @Column(name = "is_principal")
    private boolean principal;

    public enum DiagnosisType {
        PRINCIPAL, SECONDARY, COMORBIDITY, COMPLICATION, OTHER
    }
}
