package th.ac.mahidol.rama.his.common.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates Thai National ID using the official 13-digit checksum algorithm.
 *
 * Algorithm:
 *  - Multiply digits 1–12 by their positional weights (13, 12, 11, ... 2)
 *  - Sum the products
 *  - Compute: checkDigit = (11 - (sum % 11)) % 10
 *  - Compare checkDigit with the 13th digit
 */
public class ThaiNationalIdValidator
        implements ConstraintValidator<ValidThaiNationalId, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // defer to @NotNull / @NotBlank
        }

        String id = value.replaceAll("\\s|-", "");

        if (!id.matches("\\d{13}")) {
            return false;
        }

        int sum = 0;
        for (int i = 0; i < 12; i++) {
            sum += Character.getNumericValue(id.charAt(i)) * (13 - i);
        }

        int checkDigit = (11 - (sum % 11)) % 10;
        return checkDigit == Character.getNumericValue(id.charAt(12));
    }
}
