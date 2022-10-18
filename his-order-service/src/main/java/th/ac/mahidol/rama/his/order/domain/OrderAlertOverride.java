package th.ac.mahidol.rama.his.order.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Records when a physician overrides a drug interaction / allergy alert.
 * Full PDPA audit requirement – every override must be documented.
 */
@Entity
@Table(name = "order_alert_overrides")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class OrderAlertOverride {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private ClinicalOrder clinicalOrder;

    @Column(name = "alert_type", nullable = false, length = 50)
    private String alertType; // DRUG_INTERACTION, DRUG_ALLERGY, DUPLICATE_ORDER

    @Column(name = "alert_severity", length = 30)
    private String alertSeverity; // MILD, MODERATE, SEVERE, CONTRAINDICATED

    @Column(name = "alert_message", length = 1000)
    private String alertMessage;

    @Column(name = "override_reason", nullable = false, columnDefinition = "TEXT")
    private String overrideReason;

    @Column(name = "overridden_by", nullable = false, length = 50)
    private String overriddenBy;

    @CreatedDate
    @Column(name = "overridden_at", nullable = false, updatable = false)
    private Instant overriddenAt;
}
