package aston.lab.authorizationserver.notification.sender.kafka;

import aston.lab.authorizationserver.config.NotificationKafkaProperties;
import aston.lab.authorizationserver.notification.NotificationMessage;
import aston.lab.authorizationserver.notification.NotificationSender;
import aston.lab.authorizationserver.notification.sender.kafka.constant.CustomKafkaHeaders;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.kafka.common.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.support.SendResult;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RequiredArgsConstructor
@Log4j2
@Service
public class KafkaNotificationSender implements NotificationSender {

    private final NotificationKafkaProperties notificationKafkaProperties;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaTopicResolver kafkaTopicResolver;

    @Override
    public void send(NotificationMessage message) {
        String topic = kafkaTopicResolver.resolveTopic(message);
        Message<NotificationMessage> kafkaMessage = buildKafkaMessage(topic, message);

        try {
            CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(kafkaMessage);

            future.whenComplete((result, kafkaException) -> {
                if (kafkaException == null) {
                    log.info("Сообщение успешно отправлено в Kafka: topic = {}, message = {}, offset = {}",
                            topic, kafkaMessage, result.getRecordMetadata().offset());
                } else {
                    // TODO: подумать как обрабатывать
                    log.warn("Ошибка отправки сообщения в Kafka: topic = {}, message = {}, exception = {}",
                            topic, kafkaMessage, kafkaException.getMessage());
                }
            });
        } catch (KafkaException e) {
            log.warn("Ошибка отправки сообщения в Kafka: {}", e.getMessage());
            // TODO: подумать что делать с топиком, если Kafka не доступна
        } catch (Exception ignored) {
            // TODO: Тут должна быть реакция при неудачной отправке, например, когда кафка не работает
        }
    }

    private Message<NotificationMessage> buildKafkaMessage(String topic, NotificationMessage message) {
        return MessageBuilder
                .withPayload(message)
                .setHeader(KafkaHeaders.TOPIC, topic)
                .setHeader(KafkaHeaders.KEY, null)
                .setHeader(CustomKafkaHeaders.NOTIFICATION_ID, UUID.randomUUID().toString())
                .setHeader(CustomKafkaHeaders.SERVICE_SOURCE, notificationKafkaProperties.getServiceSource())
                .build();
    }

}

