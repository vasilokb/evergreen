package aston.lab.loanrequest.integration.kafka;

import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.data.repository.LoanRequestRepository;
import aston.lab.loanrequest.dto.LimitStatusPreliminaryApprovedRequestDto;
import aston.lab.loanrequest.dto.RequestStatusRejectedDto;
import aston.lab.loanrequest.dto.event.LimitStatusPreliminaryApprovedEvent;
import aston.lab.loanrequest.dto.event.RequestStatusRejectedEvent;
import aston.lab.loanrequest.service.mapper.LoanRequestDtoMapper;
import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class KafkaProducerServiceImpl implements KafkaProducerService {

    @Value("${spring.kafka.producer.topics.limit-status-preliminary-approved}")
    private String limitsEventTopicName;

    @Value("${spring.kafka.producer.topics.request-status-rejected-topic-name}")
    private String rejectEventsTopicName;

    private final LoanRequestDtoMapper loanRequestDtoMapper;
    private final LoanRequestRepository loanRequestRepository;
    private final KafkaTemplate<String, Object> limitStatusPreliminaryApprovedKafkaTemplate;
    private final KafkaTemplate<String, Object> requestStatusRejectedKafkaTemplate;

    @Autowired
    public KafkaProducerServiceImpl(
            LoanRequestDtoMapper loanRequestDtoMapper,
            LoanRequestRepository loanRequestRepository,
            @Qualifier("statusPreliminaryApprovedKafkaTemplate")
                    KafkaTemplate<String, Object> limitStatusPreliminaryApprovedKafkaTemplate,
            @Qualifier("statusRejectedKafkaTemplate")
                    KafkaTemplate<String, Object> requestStatusRejectedKafkaTemplate) {
        this.loanRequestDtoMapper = loanRequestDtoMapper;
        this.loanRequestRepository = loanRequestRepository;
        this.limitStatusPreliminaryApprovedKafkaTemplate =
                limitStatusPreliminaryApprovedKafkaTemplate;
        this.requestStatusRejectedKafkaTemplate = requestStatusRejectedKafkaTemplate;
    }

    @Override
    public void sendKafkaMessage(LimitStatusPreliminaryApprovedRequestDto requestDto) {
        try {
            LoanRequest loanRequest =
                    findLoanRequestEntity(UUID.fromString(requestDto.getRequestId()));
            LimitStatusPreliminaryApprovedEvent event =
                    loanRequestDtoMapper.toEvent(requestDto, loanRequest);

            log.info("Отправляемый event: {}", event);

            ProducerRecord<String, Object> record =
                    new ProducerRecord<>(limitsEventTopicName, event);

            record.headers()
                    .add("notificationID", loanRequest.getRequestId().toString().getBytes())
                    .add("createTimestamp", Instant.now().toString().getBytes())
                    .add("serviceSource", "MS Limit".getBytes());

            limitStatusPreliminaryApprovedKafkaTemplate.send(record).whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error(
                            "Ошибка отправки сообщения в Kafka. Топик: {}, Запрос: {}",
                            limitsEventTopicName,
                            requestDto.getRequestId(),
                            ex);
                } else {
                    log.info("Сообщение успешно отправлено в топик {}", limitsEventTopicName);
                }
            });
        } catch (Exception e) {
            log.error("Ошибка при подготовке или отправке сообщения", e);
            throw e;
        }
    }

    @Override
    public void sendRejectedMessage(RequestStatusRejectedDto requestDto) {
        try {
            LoanRequest loanRequest =
                    findLoanRequestEntity(UUID.fromString(requestDto.getRequestId()));

            RequestStatusRejectedEvent event =
                    loanRequestDtoMapper.toEvent(requestDto, loanRequest);

            log.info("Отправляемый event: {}", event);

            ProducerRecord<String, Object> record =
                    new ProducerRecord<>(rejectEventsTopicName, event);

            record.headers()
                    .add("notificationID", loanRequest.getRequestId().toString().getBytes())
                    .add("createTimestamp", Instant.now().toString().getBytes())
                    .add("serviceSource", "MS LoanRequest".getBytes());

            requestStatusRejectedKafkaTemplate.send(record).whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error(
                            "Ошибка отправки сообщения в Kafka. Топик: {}, Запрос: {}",
                            rejectEventsTopicName,
                            requestDto.getRequestId(),
                            ex);
                } else {
                    log.info("Сообщение успешно отправлено в топик {}", rejectEventsTopicName);
                }
            });
        } catch (Exception e) {
            log.error("Ошибка при подготовке или отправке сообщения", e);
            throw e;
        }
    }

    private LoanRequest findLoanRequestEntity(UUID id) {
        return loanRequestRepository
                .findById(id)
                .orElseThrow(() -> new NoSuchElementException("Заявка не найдена"));
    }
}
