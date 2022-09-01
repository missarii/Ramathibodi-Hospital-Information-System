package th.ac.mahidol.rama.his.common.exception;

public class OrderValidationException extends ClinicalException {

    public OrderValidationException(String message) {
        super("HIS-ORD-400", message);
    }

    public OrderValidationException(String message, Throwable cause) {
        super("HIS-ORD-400", message, cause);
    }
}
