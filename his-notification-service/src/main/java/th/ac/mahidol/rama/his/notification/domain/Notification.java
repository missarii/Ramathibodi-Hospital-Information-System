package th.ac.mahidol.rama.his.notification.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Outbound notification record.
 * Supports SMS, LINE, Email, and Push notification channels.
 */
@Entity
@Table(name = "notifications", indexes = {
    @Index(name = "idx_notif_recipient", columnList = "recipient_id"),
    @Index(name = "idx_notif_status", columnList = "status"),
    @Index(name = "idx_notif_type", columnList = "notification_type"),
    @Index(name = "idx_notif_created", columnList = "created_at"),
    @Index(name = "idx_notif_reference", columnList = "reference_id, reference_type")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "recipient_id", nullable = false, length = 50)
    private String recipientId; // User ID or patient HN

    @Column(name = "recipient_type", nullable = false, length = 20)
    private String recipientType; // PATIENT, DOCTOR, NURSE, STAFF

    @Column(name = "recipient_name", length = 200)
    private String recipientName;

    @Column(name = "recipient_phone", length = 20)
    private String recipientPhone;

    @Column(name = "recipient_email", length = 150)
    private String recipientEmail;

    @Column(name = "recipient_line_id", length = 100)
    private String recipientLineId;

    @Column(name = "recipient_push_token", length = 500)
    private String recipientPushToken;

    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", nullable = false)
    private NotificationType notificationType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationChannel channel;

    @Column(name = "subject", length = 200)
    private String subject;

    @Column(name = "message_body", nullable = false, columnDefinition = "TEXT")
    private String messageBody;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationStatus status = NotificationStatus.PENDING;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Column(name = "read_at")
    private Instant readAt;

    @Column(name = "retry_count")
    private int retryCount = 0;

    @Column(name = "last_error", length = 500)
    private String lastError;

    @Column(name = "reference_id", length = 50)
    private String referenceId; // e.g. appointmentId, labOrderId

    @Column(name = "reference_type", length = 50)
    private String referenceType; // APPOINTMENT, LAB_RESULT, MEDICATION, DISCHARGE

    @Column(name = "priority", length = 10)
    private String priority; // NORMAL, HIGH, CRITICAL

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public enum NotificationType {
        APPOINTMENT_REMINDER, APPOINTMENT_CONFIRMED, APPOINTMENT_CANCELLED,
        LAB_RESULT_READY, CRITICAL_LAB_VALUE,
        MEDICATION_READY, DISCHARGE_SUMMARY_READY,
        PAYMENT_DUE, PAYMENT_RECEIVED,
        SYSTEM_ALERT, GENERAL
    }

    public enum NotificationChannel { SMS, LINE, EMAIL, PUSH, IN_APP }
    public enum NotificationStatus { PENDING, SENDING, SENT, DELIVERED, READ, FAILED, CANCELLED }
}
