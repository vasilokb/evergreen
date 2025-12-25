package aston.lab.loanrequest.exception;

public class LimitFeignServerException extends RuntimeException {

    public LimitFeignServerException(String message, Throwable cause) {
        super(message, cause);
    }

    public LimitFeignServerException(String message) {
        super(message);
    }
}
