package th.ac.mahidol.rama.his.masterdata.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * Master drug catalog entry.
 * Central drug dictionary used by Order, Pharmacy, and billing services.
 * Cached in second-level cache (Hibernate) for performance.
 */
@Entity
@Table(name = "master_drugs", indexes = {
    @Index(name = "idx_drug_code", columnList = "drug_code", unique = true),
    @Index(name = "idx_drug_name_en", columnList = "name_en"),
    @Index(name = "idx_drug_name_th", columnList = "name_th"),
    @Index(name = "idx_drug_generic", columnList = "generic_name"),
    @Index(name = "idx_drug_atc", columnList = "atc_code")
})
@Cacheable
@Getter
@Setter
@NoArgsConstructor
public class MasterDrug {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "drug_code", nullable = false, unique = true, length = 30)
    private String drugCode; // Hospital formulary code

    @Column(name = "name_en", nullable = false, length = 200)
    private String nameEn;

    @Column(name = "name_th", length = 200)
    private String nameTh;

    @Column(name = "generic_name", nullable = false, length = 200)
    private String genericName; // INN Generic Name

    @Column(name = "brand_name", length = 200)
    private String brandName;

    @Column(name = "atc_code", length = 20)
    private String atcCode; // WHO ATC Classification

    @Column(name = "dosage_form", length = 50)
    private String dosageForm;

    @Column(name = "strength", length = 50)
    private String strength;

    @Column(name = "route", length = 50)
    private String route;

    @Column(name = "unit", length = 20)
    private String unit;

    @Column(name = "drug_class", length = 100)
    private String drugClass;

    @Column(name = "controlled_substance")
    private boolean controlledSubstance = false;

    @Column(name = "narcotic")
    private boolean narcotic = false;

    @Column(name = "high_alert_drug")
    private boolean highAlertDrug = false;

    @Column(name = "look_alike_sound_alike")
    private boolean lookAlikeSoundAlike = false;

    @Column(name = "formulary_status", length = 20)
    private String formularyStatus; // F (Formulary), NF (Non-Formulary), R (Restricted)

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "thai_fda_code", length = 30)
    private String thaiFdaCode;
}
