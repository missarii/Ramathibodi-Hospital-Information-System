package th.ac.mahidol.rama.his.identity.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * RBAC Role entity.
 * Clinical roles: DOCTOR, NURSE, PHARMACIST, RECEPTIONIST, LAB_TECHNICIAN,
 *                 WARD_CLERK, BILLING_STAFF, ADMIN, AUDITOR, PATIENT
 */
@Entity
@Table(name = "his_roles")
@Getter
@Setter
@NoArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private RoleName name;

    @Column(length = 255)
    private String description;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "role_permissions",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private Set<Permission> permissions = new HashSet<>();

    public enum RoleName {
        ROLE_DOCTOR,
        ROLE_NURSE,
        ROLE_PHARMACIST,
        ROLE_RECEPTIONIST,
        ROLE_LAB_TECHNICIAN,
        ROLE_WARD_CLERK,
        ROLE_BILLING_STAFF,
        ROLE_RADIOLOGY_TECH,
        ROLE_ADMIN,
        ROLE_AUDITOR,
        ROLE_PATIENT,
        ROLE_SYSTEM
    }
}
