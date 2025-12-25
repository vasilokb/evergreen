package aston.lab.limitserver.exception;

public class LimitAlreadyExistsException extends RuntimeException {

    public LimitAlreadyExistsException(String message) {
        super(message);
    }
}
