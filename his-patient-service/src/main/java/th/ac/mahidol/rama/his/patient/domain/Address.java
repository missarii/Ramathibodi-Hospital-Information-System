package th.ac.mahidol.rama.his.patient.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Embedded address value object for the Patient aggregate.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class Address {

    @Column(name = "address_line1", length = 200)
    private String addressLine1;

    @Column(name = "address_line2", length = 200)
    private String addressLine2;

    @Column(name = "subdistrict", length = 100)
    private String subdistrict; // ตำบล / แขวง

    @Column(name = "district", length = 100)
    private String district; // อำเภอ / เขต

    @Column(name = "province", length = 100)
    private String province; // จังหวัด

    @Column(name = "postal_code", length = 10)
    private String postalCode;

    @Column(name = "country", length = 50)
    private String country = "Thailand";
}
