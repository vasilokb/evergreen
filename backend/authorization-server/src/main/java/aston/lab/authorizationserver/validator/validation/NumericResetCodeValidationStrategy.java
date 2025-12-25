package aston.lab.authorizationserver.validator.validation;

public class NumericResetCodeValidationStrategy implements ResetCodeValidationStrategy {

    @Override
    public boolean isValid(String resetCode, int resetCodeLength) {
        return resetCode.matches("\\d{" + resetCodeLength + "}");
    }

    @Override
    public String message(int resetCodeLength) {
        return "Код восстановления должен состоять из " + resetCodeLength + " чисел";
    }

}
