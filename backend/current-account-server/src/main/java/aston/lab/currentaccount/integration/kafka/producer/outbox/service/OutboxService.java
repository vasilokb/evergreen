package aston.lab.currentaccount.integration.kafka.producer.outbox.service;

import aston.lab.currentaccount.integration.kafka.producer.outbox.model.OutboxEvent;
import aston.lab.currentaccount.integration.kafka.producer.outbox.repository.OutboxEventRepository;
import aston.lab.currentaccount.service.validator.ValidationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Класс для использования Kafka аутбокса
 * Скормите ему ваш ДТО и топик
 * И скушайте кусочек питсы
 * Сериализует ваше сообщение в JSON и отправляет в указанный топик
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OutboxService {

    private final OutboxEventRepository outboxRepository;

    private final ValidationService validationService;

    private final ObjectMapper objectMapper;

    public void prepareAndSaveToOutbox(Object dto, String topic){
        validationService.requireNotNullIllegalArgument(dto, "Payload must not be null");
        validationService.requireNotNullIllegalArgument(topic, "Topic must not be null");
        String payload;
        try {
            payload = objectMapper.writeValueAsString(dto);
        } catch (JsonProcessingException e) {
            log.warn(e.getMessage());
            return;
        }
        OutboxEvent event = new OutboxEvent();
        event.setTopic(topic);
        event.setPayload(payload);
        outboxRepository.save(event);
        log.info("Event created in Outbox. EventId: {}; Message: {}; Topic: {}", event.getId(), payload, topic);
    }
}
