package th.ac.mahidol.rama.his.common.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Jakarta Bean Validation constraint for Thai National ID (13-digit with Luhn-style checksum).
 */
@Documented
@Constraint(validatedBy = ThaiNationalIdValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidThaiNationalId {
    String message() default "Invalid Thai National ID";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
