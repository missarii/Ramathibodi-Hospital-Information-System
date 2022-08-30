package th.ac.mahidol.rama.his.common.exception;

public class BusinessRuleViolationException extends ClinicalException {

    public BusinessRuleViolationException(String rule, String message) {
        super("HIS-BRV-" + rule, message);
    }
}
