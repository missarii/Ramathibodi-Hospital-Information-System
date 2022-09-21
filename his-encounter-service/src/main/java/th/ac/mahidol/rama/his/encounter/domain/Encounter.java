package th.ac.mahidol.rama.his.encounter.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Clinical Encounter aggregate root (EMR).
 * Represents a single patient visit (outpatient or inpatient).
 */
@Entity
@Table(name = "encounters", indexes = {
    @Index(name = "idx_enc_patient_hn", columnList = "patient_hn"),
    @Index(name = "idx_enc_doctor", columnList = "attending_doctor_id"),
    @Index(name = "idx_enc_date", columnList = "encounter_date"),
    @Index(name = "idx_enc_status", columnList = "status"),
    @Index(name = "idx_enc_admission_id", columnList = "admission_id")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class Encounter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String encounterId; // e.g. ENC-2022-000001

    @Column(name = "patient_hn", nullable = false, length = 20)
    private String patientHn;

    @Column(name = "admission_id", length = 30)
    private String admissionId; // For inpatient encounters

    @Column(name = "attending_doctor_id", nullable = false, length = 50)
    private String attendingDoctorId;

    @Column(name = "attending_doctor_name", length = 200)
    private String attendingDoctorName;

    @Column(name = "clinic_code", length = 20)
    private String clinicCode;

    @Column(name = "ward_code", length = 20)
    private String wardCode;

    @Column(name = "encounter_date", nullable = false)
    private LocalDate encounterDate;

    @Column(name = "encounter_start")
    private Instant encounterStart;

    @Column(name = "encounter_end")
    private Instant encounterEnd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EncounterType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EncounterStatus status = EncounterStatus.OPEN;

    // --- Clinical Documentation ---
    @Column(name = "chief_complaint", length = 1000)
    private String chiefComplaint;

    @Column(name = "history_of_present_illness", columnDefinition = "TEXT")
    private String historyOfPresentIllness;

    @Column(name = "physical_examination", columnDefinition = "TEXT")
    private String physicalExamination;

    @Column(name = "assessment", columnDefinition = "TEXT")
    private String assessment;

    @Column(name = "plan", columnDefinition = "TEXT")
    private String plan;

    @Column(name = "discharge_summary", columnDefinition = "TEXT")
    private String dischargeSummary;

    @Column(name = "discharge_condition", length = 50)
    private String dischargeCondition; // STABLE, IMPROVED, DECEASED, TRANSFERRED

    // --- Diagnoses ---
    @OneToMany(mappedBy = "encounter", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EncounterDiagnosis> diagnoses = new ArrayList<>();

    // --- Vital Signs ---
    @OneToMany(mappedBy = "encounter", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VitalSign> vitalSigns = new ArrayList<>();

    @Column(name = "appointment_number", length = 30)
    private String appointmentNumber;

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

    @LastModifiedBy
    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    public enum EncounterType { OUTPATIENT, INPATIENT, EMERGENCY, TELEMEDICINE, DAY_CASE }
    public enum EncounterStatus { OPEN, IN_PROGRESS, PENDING_REVIEW, COMPLETED, CANCELLED }
}
