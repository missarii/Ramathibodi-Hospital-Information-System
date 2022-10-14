package th.ac.mahidol.rama.his.masterdata.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * ICD-10 disease classification code master.
 * Used by Encounter and Billing services. Second-level cached.
 */
@Entity
@Table(name = "icd10_codes", indexes = {
    @Index(name = "idx_icd_code", columnList = "code", unique = true),
    @Index(name = "idx_icd_desc_en", columnList = "description_en"),
    @Index(name = "idx_icd_desc_th", columnList = "description_th"),
    @Index(name = "idx_icd_chapter", columnList = "chapter_code")
})
@Cacheable
@Getter
@Setter
@NoArgsConstructor
public class Icd10Code {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code; // e.g. J06.9

    @Column(name = "description_en", nullable = false, length = 500)
    private String descriptionEn;

    @Column(name = "description_th", length = 500)
    private String descriptionTh;

    @Column(name = "chapter_code", length = 5)
    private String chapterCode;

    @Column(name = "chapter_description", length = 200)
    private String chapterDescription;

    @Column(name = "block_code", length = 10)
    private String blockCode;

    @Column(name = "is_billable")
    private boolean billable = true;

    @Column(name = "active")
    private boolean active = true;
}
