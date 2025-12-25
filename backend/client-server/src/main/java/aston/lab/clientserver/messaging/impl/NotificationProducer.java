package aston.lab.clientserver.messaging.impl;

import aston.lab.clientserver.kafka.HeaderKeys;
import aston.lab.clientserver.kafka.MessagePayload;
import aston.lab.clientserver.messaging.MessageProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationProducer implements MessageProducer {

    private final KafkaTemplate<String, MessagePayload> kafkaTemplate;

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.headers.service-source}")
    private String serviceSource;

    @Override
    public void send(MessagePayload payload) {
        Message<MessagePayload> message = MessageBuilder.withPayload(payload)
                .setHeader(KafkaHeaders.TOPIC, topic)
                .setHeader(HeaderKeys.NOTIFICATION_ID, UUID.randomUUID().toString())
                .setHeader(HeaderKeys.SERVICE_SOURCE, serviceSource)
                .build();

        CompletableFuture
                .supplyAsync(() -> {
                    try {
                        return kafkaTemplate.send(message);
                    } catch (KafkaException ex) {
                        throw new CompletionException(ex); // пробросить в CompletableFuture
                    }
                })
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error("Failed to send message to topic '{}': {}", topic, exception.getMessage());
                    } else {
                        log.info("Message sent to topic '{}'", topic);
                    }
                });
    }

}
