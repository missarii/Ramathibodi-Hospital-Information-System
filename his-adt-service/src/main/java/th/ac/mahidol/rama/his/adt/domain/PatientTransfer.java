package th.ac.mahidol.rama.his.adt.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Patient transfer record within an admission episode.
 */
@Entity
@Table(name = "patient_transfers")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class PatientTransfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admission_id", nullable = false)
    private Admission admission;

    @Column(name = "from_ward_code", length = 20)
    private String fromWardCode;

    @Column(name = "from_bed_number", length = 20)
    private String fromBedNumber;

    @Column(name = "to_ward_code", nullable = false, length = 20)
    private String toWardCode;

    @Column(name = "to_bed_number", length = 20)
    private String toBedNumber;

    @Column(name = "transfer_reason", length = 500)
    private String transferReason;

    @Column(name = "transferred_at")
    private Instant transferredAt;

    @Column(name = "ordered_by", length = 50)
    private String orderedBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @CreatedBy
    @Column(name = "created_by", length = 50)
    private String createdBy;
}
