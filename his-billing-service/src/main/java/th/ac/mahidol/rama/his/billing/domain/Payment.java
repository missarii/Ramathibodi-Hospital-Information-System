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
 * Payment record for an invoice.
 * Supports multiple payment methods and online payment integration.
 */
@Entity
@Table(name = "payments", indexes = {
    @Index(name = "idx_pay_invoice", columnList = "invoice_id"),
    @Index(name = "idx_pay_reference", columnList = "payment_reference"),
    @Index(name = "idx_pay_status", columnList = "status")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @Column(name = "payment_reference", unique = true, length = 50)
    private String paymentReference;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Column(name = "amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "currency", length = 3)
    private String currency = "THB";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;

    @Column(name = "gateway_transaction_id", length = 100)
    private String gatewayTransactionId;

    @Column(name = "payment_gateway", length = 50)
    private String paymentGateway; // OMISE, KBANK, SCB_EASY_PAY

    @Column(name = "card_last_four", length = 4)
    private String cardLastFour;

    @Column(name = "receipt_number", length = 30)
    private String receiptNumber;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "collected_by", length = 50)
    private String collectedBy;

    @Column(name = "notes", length = 500)
    private String notes;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public enum PaymentMethod {
        CASH, CREDIT_CARD, DEBIT_CARD, QR_CODE,
        BANK_TRANSFER, CHEQUE, INSURANCE_DIRECT, GOVERNMENT_SCHEME
    }

    public enum PaymentStatus { PENDING, COMPLETED, FAILED, REFUNDED, VOIDED }
}

/* Generated at 2022-08-02 09:00:00 + 315 days */
