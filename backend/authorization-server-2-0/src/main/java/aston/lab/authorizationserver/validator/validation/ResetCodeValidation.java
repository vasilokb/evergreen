package aston.lab.authorizationserver.validator.validation;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ResetCodeValidation {

    private final ResetCodeValidationStrategy strategy;
    private final int resetCodeLength;

    public boolean isValid(String resetCode) {
        return strategy.isValid(resetCode, resetCodeLength);
    }

    public String message() {
        return strategy.message(resetCodeLength);
    }

}
