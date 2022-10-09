package th.ac.mahidol.rama.his.integration.hl7;

import ca.uhn.hl7v2.HL7Exception;
import ca.uhn.hl7v2.model.Message;
import ca.uhn.hl7v2.model.v25.message.ADT_A01;
import ca.uhn.hl7v2.model.v25.message.ORU_R01;
import ca.uhn.hl7v2.model.v25.segment.MSH;
import ca.uhn.hl7v2.model.v25.segment.PID;
import ca.uhn.hl7v2.parser.PipeParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import th.ac.mahidol.rama.his.integration.dto.Hl7InboundMessage;

import java.time.Instant;
import java.time.format.DateTimeFormatter;

/**
 * HL7 v2.5 message processor for Ramathibodi HIS.
 * Handles ADT^A01 (Admission), ADT^A03 (Discharge), ORU^R01 (Lab Results).
 * Parses inbound HL7 and routes to appropriate downstream service via events.
 *
 * <p>Future: FHIR R4 adapter can be plugged in alongside this service
 * as per Phase 4 roadmap.
 */
@Slf4j
@Service
public class Hl7MessageProcessor {

    private final PipeParser pipeParser = new PipeParser();

    /**
     * Parses an incoming HL7 v2 pipe-delimited message string.
     */
    public Hl7InboundMessage parseMessage(String rawMessage) {
        try {
            Message message = pipeParser.parse(rawMessage);
            String messageType = extractMessageType(message);
            String patientId = extractPatientId(message);
            String controlId = extractControlId(message);

            log.info("Parsed HL7 message: type={}, patientId={}, controlId={}",
                    messageType, patientId, controlId);

            return new Hl7InboundMessage(messageType, patientId, controlId, rawMessage, Instant.now());
        } catch (HL7Exception e) {
            log.error("Failed to parse HL7 message: {}", e.getMessage());
            throw new RuntimeException("HL7 parse error: " + e.getMessage(), e);
        }
    }

    /**
     * Generates an HL7 v2.5 ADT^A01 admission message for outbound transmission.
     */
    public String generateAdtA01(String patientHn, String patientName,
                                  String wardCode, String admissionNumber) {
        try {
            ADT_A01 adt = new ADT_A01();
            adt.initQuickstart("ADT", "A01", "P");

            MSH msh = adt.getMSH();
            msh.getMsh3_SendingApplication().getHd1_NamespaceID().setValue("RAMA-HIS");
            msh.getMsh4_SendingFacility().getHd1_NamespaceID().setValue("RAMATHIBODI");
            msh.getMsh5_ReceivingApplication().getHd1_NamespaceID().setValue("RECEIVING-SYSTEM");
            msh.getMsh9_MessageType().getMsg1_MessageCode().setValue("ADT");
            msh.getMsh9_MessageType().getMsg2_TriggerEvent().setValue("A01");
            msh.getMsh10_MessageControlID().setValue(admissionNumber);

            PID pid = adt.getPID();
            pid.getPid3_PatientIdentifierList(0).getCx1_IDNumber().setValue(patientHn);
            pid.getPid5_PatientName(0).getXpn1_FamilyName().getFn1_Surname().setValue(patientName);

            return pipeParser.encode(adt);
        } catch (HL7Exception e) {
            log.error("Failed to generate ADT^A01: {}", e.getMessage());
            throw new RuntimeException("HL7 generation error", e);
        }
    }

    /**
     * Generates an HL7 v2.5 ORU^R01 lab result message for outbound transmission.
     */
    public String generateOruR01(String patientHn, String orderId,
                                  String testCode, String testName,
                                  String resultValue, String unit,
                                  String referenceRange, boolean critical) {
        try {
            ORU_R01 oru = new ORU_R01();
            oru.initQuickstart("ORU", "R01", "P");

            MSH msh = oru.getMSH();
            msh.getMsh3_SendingApplication().getHd1_NamespaceID().setValue("RAMA-LIS");
            msh.getMsh4_SendingFacility().getHd1_NamespaceID().setValue("RAMATHIBODI");
            msh.getMsh10_MessageControlID().setValue(orderId);

            var patResult = oru.getPATIENT_RESULT();
            var patient = patResult.getPATIENT();
            patient.getPID().getPid3_PatientIdentifierList(0)
                    .getCx1_IDNumber().setValue(patientHn);

            var orderObs = patResult.getORDER_OBSERVATION();
            var obr = orderObs.getOBR();
            obr.getObr4_UniversalServiceIdentifier()
                    .getCwe1_Identifier().setValue(testCode);
            obr.getObr4_UniversalServiceIdentifier()
                    .getCwe2_Text().setValue(testName);

            var obx = orderObs.getOBSERVATION().getOBX();
            obx.getObx3_ObservationIdentifier().getCwe1_Identifier().setValue(testCode);
            obx.getObx5_ObservationValue(0).getData().toString();
            obx.getObx7_ReferencesRange().setValue(referenceRange);
            obx.getObx8_InterpretationCodes(0).getCwe1_Identifier()
                    .setValue(critical ? "HH" : "N");

            return pipeParser.encode(oru);
        } catch (HL7Exception e) {
            log.error("Failed to generate ORU^R01: {}", e.getMessage());
            throw new RuntimeException("HL7 generation error", e);
        }
    }

    private String extractMessageType(Message message) throws HL7Exception {
        return message.getName();
    }

    private String extractPatientId(Message message) throws HL7Exception {
        try {
            var terser = new ca.uhn.hl7v2.util.Terser(message);
            return terser.get("/.PID-3-1");
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }

    private String extractControlId(Message message) throws HL7Exception {
        try {
            var terser = new ca.uhn.hl7v2.util.Terser(message);
            return terser.get("/MSH-10");
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }
}
