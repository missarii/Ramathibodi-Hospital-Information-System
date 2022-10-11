package th.ac.mahidol.rama.his.laboratory.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Individual lab test result.
 * Critical value flag triggers immediate notification to ordering physician.
 */
@Entity
@Table(name = "lab_results", indexes = {
    @Index(name = "idx_labr_order_id", columnList = "lab_order_id"),
    @Index(name = "idx_labr_critical", columnList = "critical_value, notified"),
    @Index(name = "idx_labr_test_code", columnList = "test_code")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class LabResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_order_id", nullable = false)
    private LabOrder labOrder;

    @Column(name = "test_code", nullable = false, length = 30)
    private String testCode; // e.g. CBC, BMP, LFT, UA

    @Column(name = "test_name", nullable = false, length = 200)
    private String testName;

    @Column(name = "analyte_code", length = 30)
    private String analyteCode; // e.g. HGB, WBC, PLT

    @Column(name = "analyte_name", length = 100)
    private String analyteName;

    @Column(name = "result_value", length = 100)
    private String resultValue; // Stored as string to support text results

    @Column(name = "numeric_value", precision = 15, scale = 6)
    private BigDecimal numericValue;

    @Column(name = "unit", length = 30)
    private String unit;

    @Column(name = "reference_range_low", precision = 15, scale = 6)
    private BigDecimal referenceRangeLow;

    @Column(name = "reference_range_high", precision = 15, scale = 6)
    private BigDecimal referenceRangeHigh;

    @Column(name = "reference_range_text", length = 100)
    private String referenceRangeText;

    @Enumerated(EnumType.STRING)
    @Column(name = "abnormal_flag")
    private AbnormalFlag abnormalFlag;

    @Column(name = "critical_value", nullable = false)
    private boolean criticalValue = false;

    @Column(name = "notified", nullable = false)
    private boolean notified = false;

    @Column(name = "notified_at")
    private Instant notifiedAt;

    @Column(name = "notified_to", length = 50)
    private String notifiedTo;

    @Column(name = "resulted_at")
    private Instant resultedAt;

    @Column(name = "resulted_by", length = 50)
    private String resultedBy;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "verified_by", length = 50)
    private String verifiedBy;

    @Column(name = "comments", length = 500)
    private String comments;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public enum AbnormalFlag { N, L, H, LL, HH, A }  // Normal, Low, High, Critical Low, Critical High, Abnormal
}
