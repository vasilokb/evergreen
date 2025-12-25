package aston.lab.currentaccount.integration.kafka.producer.outbox.processor;

import aston.lab.currentaccount.integration.kafka.producer.KafkaMessageProducerString;
import aston.lab.currentaccount.integration.kafka.producer.outbox.model.OutboxEvent;
import aston.lab.currentaccount.integration.kafka.producer.outbox.properties.OutboxProperties;
import aston.lab.currentaccount.integration.kafka.producer.outbox.repository.OutboxEventRepository;
import aston.lab.currentaccount.exception.KafkaMessageNotSentException;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;


@Service
@Slf4j
public class OutboxProcessor {
    private final OutboxEventRepository outboxRepo;
    private final KafkaMessageProducerString producer;
    private final int EVENTS_PER_WORK;
    private final OutboxProperties outboxProperties;

    public OutboxProcessor(OutboxEventRepository outboxRepo,
                           KafkaMessageProducerString producer,
                           OutboxProperties outboxProperties) {
        this.outboxRepo = outboxRepo;
        this.producer = producer;
        this.EVENTS_PER_WORK = outboxProperties.getEventsPerWork();
        this.outboxProperties = outboxProperties;
    }
    @PostConstruct
    void init(){
        log.info("OutboxProcessor initiated: events per work: {}; initial delay: {} ms; working delay: {} ms",
                EVENTS_PER_WORK,
                outboxProperties.getInitialDelayMs(),
                outboxProperties.getDelayMs());
    }

    @Scheduled(fixedDelayString = "${app.kafka-outbox.delay-ms}",
            initialDelayString = "${app.kafka-outbox.initial-delay-ms}")
    @Transactional
    public void processOutbox() {
        log.info("OutboxProcessor started work. Target: {} events", EVENTS_PER_WORK);
        try {
            List<OutboxEvent> events = outboxRepo.findForUpdateSkipLocked(EVENTS_PER_WORK);
            log.info("OutboxProcessor is working with {} events", events.size());
            for (OutboxEvent event : events) {
                try {
                    producer.sendMessage(event.getTopic(), event.getPayload());
                    outboxRepo.delete(event);
                    log.info("Message sent to Kafka. Topic: " + event.getTopic() + "; message: " + event.getPayload());
                } catch (KafkaMessageNotSentException e) {
                    log.error("KafkaMessageNotSentException occurred while sending kafka message");
                }
            }
        }catch (DataAccessException e){
            log.error("DataAccessException occurred while processing outbox scheduler. \n{}", String.valueOf(e));
        } catch(Exception e) {
            log.error("Unexpected exception occurred while processing outbox scheduler. \n{}", String.valueOf(e));
        }
        log.info("OutboxProcessor finished, unprocessed events: " + outboxRepo.count());
    }
}