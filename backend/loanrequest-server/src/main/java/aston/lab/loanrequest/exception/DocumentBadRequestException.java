package aston.lab.loanrequest.exception;

public class DocumentBadRequestException extends RuntimeException {

    public DocumentBadRequestException(String message) {
        super(message);
    }

    public DocumentBadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
