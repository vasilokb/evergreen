package aston.lab.clientserver.exception;

/**
 * Исключение в случае попытки сохранить уже существующего клиента
 */
public class ClientExistsException extends RuntimeException {

    public ClientExistsException(String message) {
        super(message);
    }

}
