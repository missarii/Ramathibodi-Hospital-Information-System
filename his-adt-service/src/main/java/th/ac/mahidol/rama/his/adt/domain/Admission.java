package th.ac.mahidol.rama.his.adt.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * ADT – Admission aggregate root.
 * Manages inpatient admission, bed allocation, transfers, and discharge.
 */
@Entity
@Table(name = "admissions", indexes = {
    @Index(name = "idx_adm_patient_hn", columnList = "patient_hn"),
    @Index(name = "idx_adm_number", columnList = "admission_number"),
    @Index(name = "idx_adm_status", columnList = "status"),
    @Index(name = "idx_adm_ward", columnList = "current_ward_code"),
    @Index(name = "idx_adm_bed", columnList = "current_bed_id"),
    @Index(name = "idx_adm_date", columnList = "admission_date")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class Admission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "admission_number", nullable = false, unique = true, length = 30)
    private String admissionNumber;

    @Column(name = "patient_hn", nullable = false, length = 20)
    private String patientHn;

    @Column(name = "admitting_doctor_id", nullable = false, length = 50)
    private String admittingDoctorId;

    @Column(name = "admitting_doctor_name", length = 200)
    private String admittingDoctorName;

    @Column(name = "attending_doctor_id", length = 50)
    private String attendingDoctorId;

    @Column(name = "primary_diagnosis_code", length = 10)
    private String primaryDiagnosisCode;

    @Column(name = "primary_diagnosis_desc", length = 255)
    private String primaryDiagnosisDescription;

    @Column(name = "admission_type", length = 30)
    private String admissionType; // ELECTIVE, EMERGENCY, TRANSFER, DAY_CASE

    @Column(name = "admission_date", nullable = false)
    private LocalDate admissionDate;

    @Column(name = "admission_time")
    private Instant admissionTime;

    @Column(name = "expected_discharge_date")
    private LocalDate expectedDischargeDate;

    @Column(name = "actual_discharge_date")
    private LocalDate actualDischargeDate;

    @Column(name = "discharge_time")
    private Instant dischargeTime;

    @Column(name = "discharge_condition", length = 50)
    private String dischargeCondition;

    @Column(name = "discharge_disposition", length = 50)
    private String dischargeDisposition; // HOME, TRANSFER, DECEASED, AMA (Against Medical Advice)

    @Column(name = "current_ward_code", length = 20)
    private String currentWardCode;

    @Column(name = "current_ward_name", length = 100)
    private String currentWardName;

    @Column(name = "current_bed_id")
    private Long currentBedId;

    @Column(name = "current_bed_number", length = 20)
    private String currentBedNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AdmissionStatus status = AdmissionStatus.ACTIVE;

    @Column(name = "insurance_scheme", length = 50)
    private String insuranceScheme;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    // Transfer history
    @OneToMany(mappedBy = "admission", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PatientTransfer> transfers = new ArrayList<>();

    @Version
    private Long version;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    @CreatedBy
    @Column(name = "created_by", length = 50)
    private String createdBy;

    public enum AdmissionStatus { ACTIVE, DISCHARGED, TRANSFERRED, CANCELLED }
}
