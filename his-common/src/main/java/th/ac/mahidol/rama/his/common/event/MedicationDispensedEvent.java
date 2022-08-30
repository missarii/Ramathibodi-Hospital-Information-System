package th.ac.mahidol.rama.his.common.event;

import lombok.Getter;

/**
 * Fired when a medication has been dispensed by the pharmacy.
 * Consumed by: Notification Service, Order Service, Billing Service.
 */
@Getter
public final class MedicationDispensedEvent extends DomainEvent {

    public static final String EVENT_TYPE = "MEDICATION_DISPENSED";

    private final String prescriptionId;
    private final String patientHn;
    private final String drugCode;
    private final String drugName;
    private final double quantity;
    private final String unit;
    private final String dispensedBy;

    public MedicationDispensedEvent(String prescriptionId, String patientHn,
                                     String drugCode, String drugName,
                                     double quantity, String unit, String dispensedBy) {
        super(EVENT_TYPE, "pharmacy-service");
        this.prescriptionId = prescriptionId;
        this.patientHn = patientHn;
        this.drugCode = drugCode;
        this.drugName = drugName;
        this.quantity = quantity;
        this.unit = unit;
        this.dispensedBy = dispensedBy;
    }
}
