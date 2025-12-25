package aston.lab.loanrequest.exception;

public class LimitBadRequestException extends RuntimeException {

    public LimitBadRequestException(String message) {
        super(message);
    }

    public LimitBadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
