package aston.lab.limitserver.exception;

public class LoanLimitInsufficientException extends RuntimeException {

    public LoanLimitInsufficientException(String message) {
        super(message);
    }
}
