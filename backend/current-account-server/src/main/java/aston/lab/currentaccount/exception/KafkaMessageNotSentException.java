package aston.lab.currentaccount.exception;

public class KafkaMessageNotSentException extends RuntimeException {

    public KafkaMessageNotSentException(String message) {
        super(message);
    }
}
