package th.ac.mahidol.rama.his.common.event;

import lombok.Getter;

/**
 * Fired when a patient is admitted to the hospital.
 * Consumed by: Billing, Notification, Encounter Services.
 */
@Getter
public final class PatientAdmittedEvent extends DomainEvent {

    public static final String EVENT_TYPE = "PATIENT_ADMITTED";

    private final String admissionId;
    private final String patientHn;
    private final String wardCode;
    private final String bedNumber;
    private final String admittingDoctorId;
    private final String primaryDiagnosis;

    public PatientAdmittedEvent(String admissionId, String patientHn,
                                  String wardCode, String bedNumber,
                                  String admittingDoctorId, String primaryDiagnosis) {
        super(EVENT_TYPE, "adt-service");
        this.admissionId = admissionId;
        this.patientHn = patientHn;
        this.wardCode = wardCode;
        this.bedNumber = bedNumber;
        this.admittingDoctorId = admittingDoctorId;
        this.primaryDiagnosis = primaryDiagnosis;
    }
}
