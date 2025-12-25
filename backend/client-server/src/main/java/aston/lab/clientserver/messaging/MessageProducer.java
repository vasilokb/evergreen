package aston.lab.clientserver.messaging;

import aston.lab.clientserver.kafka.MessagePayload;

public interface MessageProducer {

    void send(MessagePayload payload);

}
