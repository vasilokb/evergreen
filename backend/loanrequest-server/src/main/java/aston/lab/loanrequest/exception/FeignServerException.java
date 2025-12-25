package aston.lab.loanrequest.exception;

public class FeignServerException extends RuntimeException {

    public FeignServerException(String message, Throwable cause) {
        super(message, cause);
    }

    public FeignServerException(String message) {
        super(message);
    }
}
