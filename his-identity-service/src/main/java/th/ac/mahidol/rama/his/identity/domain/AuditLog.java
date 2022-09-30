package th.ac.mahidol.rama.his.identity.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Clinical audit log entity – records every access and modification to patient data.
 * Retained for regulatory period per PDPA and hospital accreditation requirements.
 */
@Entity
@Table(name = "audit_log", indexes = {
    @Index(name = "idx_audit_user", columnList = "performed_by"),
    @Index(name = "idx_audit_patient_hn", columnList = "patient_hn"),
    @Index(name = "idx_audit_created", columnList = "created_at"),
    @Index(name = "idx_audit_resource", columnList = "resource_type, resource_id")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "performed_by", nullable = false, length = 50)
    private String performedBy; // username

    @Column(name = "performed_by_role", length = 50)
    private String performedByRole;

    @Column(name = "patient_hn", length = 20)
    private String patientHn; // null for non-patient resources

    @Column(name = "resource_type", nullable = false, length = 50)
    private String resourceType; // e.g. "PATIENT", "ORDER", "LAB_RESULT"

    @Column(name = "resource_id", length = 100)
    private String resourceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuditAction action;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 255)
    private String userAgent;

    @Column(name = "request_details", columnDefinition = "TEXT")
    private String requestDetails;

    @Column(name = "result_status", length = 20)
    private String resultStatus; // SUCCESS, DENIED, ERROR

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public enum AuditAction {
        LOGIN, LOGOUT,
        VIEW, CREATE, UPDATE, DELETE,
        APPROVE, REJECT, DISPENSE,
        PRINT, EXPORT, SEARCH
    }
}
