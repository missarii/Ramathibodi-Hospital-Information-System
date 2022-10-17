package th.ac.mahidol.rama.his.order.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * CPOE (Computerized Physician Order Entry) aggregate root.
 * Supports medication, laboratory, and imaging orders with alert checking.
 */
@Entity
@Table(name = "clinical_orders", indexes = {
    @Index(name = "idx_order_patient_hn", columnList = "patient_hn"),
    @Index(name = "idx_order_encounter", columnList = "encounter_id"),
    @Index(name = "idx_order_doctor", columnList = "ordering_doctor_id"),
    @Index(name = "idx_order_status", columnList = "status"),
    @Index(name = "idx_order_type", columnList = "order_type"),
    @Index(name = "idx_order_created", columnList = "created_at")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class ClinicalOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number", nullable = false, unique = true, length = 30)
    private String orderNumber;

    @Column(name = "patient_hn", nullable = false, length = 20)
    private String patientHn;

    @Column(name = "encounter_id", length = 30)
    private String encounterId;

    @Column(name = "admission_id", length = 30)
    private String admissionId;

    @Column(name = "ordering_doctor_id", nullable = false, length = 50)
    private String orderingDoctorId;

    @Column(name = "ordering_doctor_name", length = 200)
    private String orderingDoctorName;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false)
    private OrderType orderType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderPriority priority = OrderPriority.ROUTINE;

    @Column(name = "ordered_at")
    private Instant orderedAt;

    @Column(name = "start_date")
    private Instant startDate;

    @Column(name = "stop_date")
    private Instant stopDate;

    @Column(name = "clinical_notes", columnDefinition = "TEXT")
    private String clinicalNotes;

    @Column(name = "diagnosis_code", length = 10)
    private String diagnosisCode; // ICD-10 indication

    // --- Order Items ---
    @OneToMany(mappedBy = "clinicalOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    // --- Alert Overrides ---
    @OneToMany(mappedBy = "clinicalOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderAlertOverride> alertOverrides = new ArrayList<>();

    @Column(name = "verified_by", length = 50)
    private String verifiedBy;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "dispensed_at")
    private Instant dispensedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "cancelled_reason", length = 500)
    private String cancelledReason;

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

    public enum OrderType { MEDICATION, LABORATORY, IMAGING, PROCEDURE, DIET, NURSING }
    public enum OrderStatus { PENDING, VERIFIED, SENT, IN_PROGRESS, COMPLETED, CANCELLED, HELD }
    public enum OrderPriority { ROUTINE, URGENT, STAT, PRN }
}
