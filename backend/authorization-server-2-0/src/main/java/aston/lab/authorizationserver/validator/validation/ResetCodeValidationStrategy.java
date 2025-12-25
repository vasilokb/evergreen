package aston.lab.authorizationserver.validator.validation;

public interface ResetCodeValidationStrategy {

    boolean isValid(String resetCode, int resetCodeLength);

    String message(int resetCodeLength);

}
