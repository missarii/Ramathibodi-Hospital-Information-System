package th.ac.mahidol.rama.his.billing.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Individual billing charge line item.
 */
@Entity
@Table(name = "billing_charges")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class BillingCharge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @Column(name = "service_code", nullable = false, length = 30)
    private String serviceCode;

    @Column(name = "service_name", nullable = false, length = 200)
    private String serviceName;

    @Enumerated(EnumType.STRING)
    @Column(name = "charge_category", nullable = false)
    private ChargeCategory chargeCategory;

    @Column(name = "unit_price", precision = 12, scale = 4, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "quantity", precision = 10, scale = 2, nullable = false)
    private BigDecimal quantity;

    @Column(name = "amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "insurance_covered", precision = 12, scale = 2)
    private BigDecimal insuranceCovered = BigDecimal.ZERO;

    @Column(name = "patient_share", precision = 12, scale = 2)
    private BigDecimal patientShare = BigDecimal.ZERO;

    @Column(name = "source_order_number", length = 30)
    private String sourceOrderNumber;

    @Column(name = "source_department", length = 50)
    private String sourceDepartment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChargeStatus status = ChargeStatus.ACTIVE;

    @Column(name = "charged_at")
    private Instant chargedAt;

    @Column(name = "charged_by", length = 50)
    private String chargedBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public enum ChargeCategory {
        CONSULTATION, MEDICATION, LABORATORY, IMAGING,
        PROCEDURE, NURSING, ROOM_BOARD, SUPPLIES, OTHER
    }

    public enum ChargeStatus { ACTIVE, VOIDED, DISPUTED }
}
