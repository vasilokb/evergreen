package aston.lab.authorizationserver.exception;

public class PasswordUsedEarlierException extends RuntimeException {

    public PasswordUsedEarlierException() {
        super("Пароль уже использовался ранее");
    }

}

