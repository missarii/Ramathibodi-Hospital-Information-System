package th.ac.mahidol.rama.his.common.exception;

public class ResourceNotFoundException extends ClinicalException {

    public ResourceNotFoundException(String resource, Object id) {
        super("HIS-404", resource + " not found with id: " + id);
    }

    public ResourceNotFoundException(String message) {
        super("HIS-404", message);
    }
}
