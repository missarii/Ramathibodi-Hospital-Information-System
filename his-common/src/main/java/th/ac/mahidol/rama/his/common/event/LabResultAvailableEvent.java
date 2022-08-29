package th.ac.mahidol.rama.his.common.event;

import lombok.Getter;

/**
 * Fired when a lab result is available and possibly critical.
 * Consumed by: Notification Service, Encounter Service, Order Service.
 */
@Getter
public final class LabResultAvailableEvent extends DomainEvent {

    public static final String EVENT_TYPE = "LAB_RESULT_AVAILABLE";

    private final String orderId;
    private final String patientHn;
    private final String testCode;
    private final String testName;
    private final String resultValue;
    private final String unit;
    private final String referenceRange;
    private final boolean criticalValue;
    private final String orderingDoctorId;

    public LabResultAvailableEvent(String orderId, String patientHn, String testCode,
                                    String testName, String resultValue, String unit,
                                    String referenceRange, boolean criticalValue,
                                    String orderingDoctorId) {
        super(EVENT_TYPE, "laboratory-service");
        this.orderId = orderId;
        this.patientHn = patientHn;
        this.testCode = testCode;
        this.testName = testName;
        this.resultValue = resultValue;
        this.unit = unit;
        this.referenceRange = referenceRange;
        this.criticalValue = criticalValue;
        this.orderingDoctorId = orderingDoctorId;
    }
}
