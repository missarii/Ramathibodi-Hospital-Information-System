package th.ac.mahidol.rama.his.appointment.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Appointment aggregate root.
 * Supports online booking, counter booking, and mobile check-in.
 */
@Entity
@Table(name = "appointments", indexes = {
    @Index(name = "idx_apt_patient_hn", columnList = "patient_hn"),
    @Index(name = "idx_apt_doctor", columnList = "doctor_id"),
    @Index(name = "idx_apt_date", columnList = "appointment_date"),
    @Index(name = "idx_apt_status", columnList = "status"),
    @Index(name = "idx_apt_queue", columnList = "appointment_date, clinic_code, status")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String appointmentNumber; // e.g. APT-2022-000001

    @Column(name = "patient_hn", nullable = false, length = 20)
    private String patientHn;

    @Column(name = "doctor_id", nullable = false, length = 50)
    private String doctorId;

    @Column(name = "doctor_name", length = 200)
    private String doctorName;

    @Column(name = "clinic_code", nullable = false, length = 20)
    private String clinicCode; // e.g. CARD, ORT, NEURO

    @Column(name = "clinic_name", length = 100)
    private String clinicName;

    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    @Column(name = "appointment_time", nullable = false)
    private LocalTime appointmentTime;

    @Column(name = "slot_duration_minutes")
    private int slotDurationMinutes = 15;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;

    @Column(name = "queue_number", length = 10)
    private String queueNumber;

    @Column(name = "visit_reason", length = 500)
    private String visitReason;

    @Column(name = "special_instructions", length = 500)
    private String specialInstructions;

    @Column(name = "referral_from", length = 100)
    private String referralFrom;

    @Column(name = "check_in_time")
    private Instant checkInTime;

    @Column(name = "check_in_channel", length = 20)
    private String checkInChannel; // COUNTER, MOBILE_APP, KIOSK

    @Column(name = "completed_time")
    private Instant completedTime;

    @Column(name = "cancellation_reason", length = 500)
    private String cancellationReason;

    @Column(name = "cancelled_by", length = 50)
    private String cancelledBy;

    @Column(name = "reminded_at")
    private Instant remindedAt;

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

    public boolean canCancel() {
        return status == AppointmentStatus.SCHEDULED || status == AppointmentStatus.CONFIRMED;
    }

    public boolean canCheckIn() {
        return status == AppointmentStatus.CONFIRMED || status == AppointmentStatus.SCHEDULED;
    }

    public enum AppointmentType {
        NEW_PATIENT, FOLLOW_UP, EMERGENCY, REFERRAL, TELEMEDICINE
    }

    public enum AppointmentStatus {
        SCHEDULED, CONFIRMED, CHECKED_IN, WITH_DOCTOR,
        COMPLETED, CANCELLED, NO_SHOW, RESCHEDULED
    }
}
