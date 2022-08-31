package th.ac.mahidol.rama.his.common.exception;

/**
 * Root exception for all HIS clinical domain errors.
 * All service-specific exceptions must extend this class.
 */
public abstract class ClinicalException extends RuntimeException {

    private final String errorCode;

    protected ClinicalException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    protected ClinicalException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
