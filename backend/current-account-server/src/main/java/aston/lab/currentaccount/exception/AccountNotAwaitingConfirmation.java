package aston.lab.currentaccount.exception;

public class AccountNotAwaitingConfirmation extends RuntimeException {
    public AccountNotAwaitingConfirmation(String message) {
        super(message);
    }
}
