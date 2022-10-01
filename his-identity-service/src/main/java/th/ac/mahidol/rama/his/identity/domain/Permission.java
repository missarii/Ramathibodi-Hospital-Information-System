package th.ac.mahidol.rama.his.identity.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * Fine-grained permission entity for RBAC.
 * Examples: PATIENT_READ, ORDER_WRITE, PHARMACY_DISPENSE, BILLING_VIEW, AUDIT_READ
 */
@Entity
@Table(name = "his_permissions")
@Getter
@Setter
@NoArgsConstructor
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name; // e.g. "PATIENT_READ", "ORDER_WRITE"

    @Column(length = 255)
    private String description;

    @Column(nullable = false, length = 50)
    private String resource; // e.g. "PATIENT", "ORDER", "PHARMACY"

    @Column(nullable = false, length = 20)
    private String action; // e.g. "READ", "WRITE", "DELETE", "APPROVE"
}
