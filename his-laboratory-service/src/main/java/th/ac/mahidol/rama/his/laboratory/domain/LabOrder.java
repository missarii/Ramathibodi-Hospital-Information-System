package th.ac.mahidol.rama.his.laboratory.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Laboratory order aggregate root (LIS).
 * Manages sample tracking and result posting with critical value alerts.
 */
@Entity
@Table(name = "lab_orders", indexes = {
    @Index(name = "idx_lab_patient_hn", columnList = "patient_hn"),
    @Index(name = "idx_lab_order_number", columnList = "lab_order_number"),
    @Index(name = "idx_lab_status", columnList = "status"),
    @Index(name = "idx_lab_barcode", columnList = "barcode")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class LabOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lab_order_number", nullable = false, unique = true, length = 30)
    private String labOrderNumber;

    @Column(name = "source_order_number", length = 30)
    private String sourceOrderNumber; // CPOE order number

    @Column(name = "patient_hn", nullable = false, length = 20)
    private String patientHn;

    @Column(name = "encounter_id", length = 30)
    private String encounterId;

    @Column(name = "ordering_doctor_id", length = 50)
    private String orderingDoctorId;

    @Column(name = "barcode", length = 50)
    private String barcode; // Sample tube barcode

    @Column(name = "specimen_type", length = 50)
    private String specimenType; // BLOOD, URINE, CSF, SWAB, STOOL, TISSUE

    @Column(name = "specimen_collected_at")
    private Instant specimenCollectedAt;

    @Column(name = "specimen_received_at")
    private Instant specimenReceivedAt;

    @Column(name = "collected_by", length = 50)
    private String collectedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LabOrderStatus status = LabOrderStatus.ORDERED;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderPriority priority = OrderPriority.ROUTINE;

    @OneToMany(mappedBy = "labOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LabResult> results = new ArrayList<>();

    @Column(name = "notes", length = 500)
    private String notes;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    public enum LabOrderStatus {
        ORDERED, SPECIMEN_COLLECTED, SPECIMEN_RECEIVED,
        IN_PROCESS, RESULTED, VERIFIED, CANCELLED, REJECTED
    }

    public enum OrderPriority { ROUTINE, URGENT, STAT }
}
