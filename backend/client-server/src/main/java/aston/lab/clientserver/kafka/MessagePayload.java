package aston.lab.clientserver.kafka;

public record MessagePayload(

        String channel,
        String recipient,
        MessageBody body

) {
}
