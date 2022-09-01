package th.ac.mahidol.rama.his.common.exception;

public class DrugInteractionException extends ClinicalException {

    public DrugInteractionException(String drugA, String drugB, String severity) {
        super("HIS-DI-" + severity.toUpperCase(),
              String.format("Drug interaction detected between '%s' and '%s' [Severity: %s]",
                            drugA, drugB, severity));
    }
}
