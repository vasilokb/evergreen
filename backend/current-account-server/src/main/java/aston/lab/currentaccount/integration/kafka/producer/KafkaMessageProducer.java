package aston.lab.currentaccount.integration.kafka.producer;

import aston.lab.currentaccount.config.properties.KafkaProperties;
import aston.lab.currentaccount.exception.KafkaMessageNotSentException;
import aston.lab.currentaccount.integration.kafka.producer.dto.StatusChangedNotificationDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@RequiredArgsConstructor
@Slf4j
@Service
public class KafkaMessageProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaProperties kafkaProperties;

    public void sendStatusChanged(String topic, StatusChangedNotificationDto message) {
        ProducerRecord<String, Object> record = new ProducerRecord<>(topic, message);
        record.headers().add("notificationId", UUID.randomUUID().toString().getBytes(StandardCharsets.UTF_8));
        record.headers().add("createTimestamp", OffsetDateTime.now().toString().getBytes(StandardCharsets.UTF_8));
        record.headers().add("serviceSource", kafkaProperties.getHeaders().getServiceSource().getBytes(StandardCharsets.UTF_8));

        try {
            SendResult<String, Object> result = kafkaTemplate.send(record).get();
            log.info("Message to topic {} sent: {} on partition {} with offset {}",
                    topic,
                    message,
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
        } catch (InterruptedException | ExecutionException e) {
            log.error("Unable to send to topic {} message: {} due to {}",
                    topic,
                    message,
                    e.getLocalizedMessage());
            throw new KafkaMessageNotSentException(e.getMessage());
        }
    }
}
