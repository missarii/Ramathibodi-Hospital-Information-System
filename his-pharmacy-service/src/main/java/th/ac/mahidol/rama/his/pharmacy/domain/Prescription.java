package th.ac.mahidol.rama.his.pharmacy.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Pharmacy Prescription aggregate root.
 * Manages the dispensing workflow from prescription validation to delivery.
 */
@Entity
@Table(name = "prescriptions", indexes = {
    @Index(name = "idx_rx_patient_hn", columnList = "patient_hn"),
    @Index(name = "idx_rx_number", columnList = "prescription_number"),
    @Index(name = "idx_rx_order_number", columnList = "order_number"),
    @Index(name = "idx_rx_status", columnList = "status"),
    @Index(name = "idx_rx_date", columnList = "prescription_date")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "prescription_number", nullable = false, unique = true, length = 30)
    private String prescriptionNumber;

    @Column(name = "order_number", length = 30)
    private String orderNumber; // Source CPOE order

    @Column(name = "patient_hn", nullable = false, length = 20)
    private String patientHn;

    @Column(name = "encounter_id", length = 30)
    private String encounterId;

    @Column(name = "prescribing_doctor_id", nullable = false, length = 50)
    private String prescribingDoctorId;

    @Column(name = "prescribing_doctor_name", length = 200)
    private String prescribingDoctorName;

    @Column(name = "prescription_date", nullable = false)
    private LocalDate prescriptionDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PrescriptionStatus status = PrescriptionStatus.PENDING_VALIDATION;

    @Enumerated(EnumType.STRING)
    @Column(name = "dispensing_location")
    private DispensingLocation dispensingLocation;

    @OneToMany(mappedBy = "prescription", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PrescriptionItem> items = new ArrayList<>();

    @Column(name = "validated_by", length = 50)
    private String validatedBy;

    @Column(name = "validated_at")
    private Instant validatedAt;

    @Column(name = "dispensed_by", length = 50)
    private String dispensedBy;

    @Column(name = "dispensed_at")
    private Instant dispensedAt;

    @Column(name = "collected_by", length = 100)
    private String collectedBy; // Patient or representative

    @Column(name = "collected_at")
    private Instant collectedAt;

    @Column(name = "counselling_notes", columnDefinition = "TEXT")
    private String counsellingNotes;

    @Column(name = "total_cost", precision = 12, scale = 2)
    private BigDecimal totalCost;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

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

    public enum PrescriptionStatus {
        PENDING_VALIDATION, VALIDATED, REJECTED,
        DISPENSING, READY_FOR_COLLECTION, COLLECTED, CANCELLED
    }

    public enum DispensingLocation {
        OP_PHARMACY, IP_PHARMACY, OPD_1, OPD_2, WARD_PHARMACY, EMERGENCY
    }
}
