package th.ac.mahidol.rama.his.adt.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * Hospital Bed entity.
 * Managed by ADT service for real-time bed status and allocation.
 */
@Entity
@Table(name = "beds", indexes = {
    @Index(name = "idx_bed_ward", columnList = "ward_code"),
    @Index(name = "idx_bed_number", columnList = "ward_code, bed_number", unique = true),
    @Index(name = "idx_bed_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
public class Bed {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ward_code", nullable = false, length = 20)
    private String wardCode;

    @Column(name = "ward_name", length = 100)
    private String wardName;

    @Column(name = "bed_number", nullable = false, length = 20)
    private String bedNumber;

    @Column(name = "room_number", length = 20)
    private String roomNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "bed_type", nullable = false)
    private BedType bedType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BedStatus status = BedStatus.AVAILABLE;

    @Column(name = "current_patient_hn", length = 20)
    private String currentPatientHn;

    @Column(name = "current_admission_id", length = 30)
    private String currentAdmissionId;

    @Column(name = "is_isolation")
    private boolean isolation = false;

    @Column(name = "floor_number")
    private Integer floorNumber;

    @Column(name = "building", length = 50)
    private String building;

    @Version
    private Long version;

    public boolean isAvailable() {
        return status == BedStatus.AVAILABLE;
    }

    public enum BedType {
        GENERAL, PRIVATE, SEMI_PRIVATE, ICU, NICU, PICU, HDU, EMERGENCY, DAY_CASE
    }

    public enum BedStatus {
        AVAILABLE, OCCUPIED, RESERVED, MAINTENANCE, CLEANING
    }
}
