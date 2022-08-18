package th.ac.mahidol.rama.his.billing.domain;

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
 * Billing Invoice aggregate root.
 * Supports charge capture, itemized billing, insurance claims, and online payment.
 */
@Entity
@Table(name = "invoices", indexes = {
    @Index(name = "idx_inv_patient_hn", columnList = "patient_hn"),
    @Index(name = "idx_inv_number", columnList = "invoice_number"),
    @Index(name = "idx_inv_admission", columnList = "admission_id"),
    @Index(name = "idx_inv_encounter", columnList = "encounter_id"),
    @Index(name = "idx_inv_status", columnList = "status"),
    @Index(name = "idx_inv_date", columnList = "invoice_date")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invoice_number", nullable = false, unique = true, length = 30)
    private String invoiceNumber;

    @Column(name = "patient_hn", nullable = false, length = 20)
    private String patientHn;

    @Column(name = "encounter_id", length = 30)
    private String encounterId;

    @Column(name = "admission_id", length = 30)
    private String admissionId;

    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvoiceStatus status = InvoiceStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "visit_type")
    private VisitType visitType;

    @Column(name = "insurance_scheme", length = 50)
    private String insuranceScheme; // UC, OFC, SSS, PRIVATE, SELF_PAY

    @Column(name = "insurance_claim_number", length = 50)
    private String insuranceClaimNumber;

    @Column(name = "insurance_approved_amount", precision = 12, scale = 2)
    private BigDecimal insuranceApprovedAmount = BigDecimal.ZERO;

    @Column(name = "patient_responsibility_amount", precision = 12, scale = 2)
    private BigDecimal patientResponsibilityAmount = BigDecimal.ZERO;

    @Column(name = "subtotal", precision = 12, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "discount_amount", precision = 12, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "tax_amount", precision = 12, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "paid_amount", precision = 12, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Column(name = "balance_due", precision = 12, scale = 2)
    private BigDecimal balanceDue = BigDecimal.ZERO;

    @Column(name = "currency", length = 3)
    private String currency = "THB";

    // --- Charges / Line Items ---
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BillingCharge> charges = new ArrayList<>();

    // --- Payments ---
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Payment> payments = new ArrayList<>();

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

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

    public void recalculateTotals() {
        this.subtotal = charges.stream()
                .filter(c -> c.getStatus() != BillingCharge.ChargeStatus.VOIDED)
                .map(BillingCharge::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalAmount = subtotal.subtract(discountAmount).add(taxAmount);
        this.paidAmount = payments.stream()
                .filter(p -> p.getStatus() == Payment.PaymentStatus.COMPLETED)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.balanceDue = totalAmount.subtract(paidAmount);
    }

    public enum InvoiceStatus { DRAFT, FINALIZED, PARTIALLY_PAID, PAID, VOIDED, WRITTEN_OFF }
    public enum VisitType { OUTPATIENT, INPATIENT, EMERGENCY, DAY_CASE }
}
