package th.ac.mahidol.rama.his.patient.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class EmergencyContact {

    @Column(length = 200)
    private String name;

    @Column(length = 20)
    private String phone;

    @Column(length = 50)
    private String relationship;
}
