package aston.lab.currentaccount.exception;

import lombok.Getter;

@Getter
public class ClientStatusConflictException extends RuntimeException{
    private final String clientStatus;

    public ClientStatusConflictException(String clientStatus, String message) {
        super(message);
        this.clientStatus = clientStatus;
    }
}
