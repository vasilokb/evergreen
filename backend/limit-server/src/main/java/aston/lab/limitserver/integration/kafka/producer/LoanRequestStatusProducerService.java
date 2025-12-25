package aston.lab.limitserver.integration.kafka.producer;

import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.data.repository.LoanLimitRepository;
import aston.lab.limitserver.dto.EnrichStatusRequestDto;
import aston.lab.limitserver.dto.LoanRequestApprovedStatusResponseDto;
import aston.lab.limitserver.exception.LimitNotFoundException;
import aston.lab.limitserver.integration.kafka.constant.NotificationChannel;
import aston.lab.limitserver.integration.kafka.dto.LoanRequestApprovedEventDto;
import aston.lab.limitserver.integration.kafka.dto.LoanRequestApprovedNotificationDto;
import aston.lab.limitserver.integration.orchestrator.dto.response.EnrichLoanRequestResponseDto;
import aston.lab.limitserver.integration.orchestrator.feign.OrchestratorFeignClient;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class LoanRequestStatusProducerService {

    private final KafkaTemplate<String, LoanRequestApprovedStatusResponseDto> kafkaTemplate;
    private final OrchestratorFeignClient orchestratorFeignClient;
    private final LoanLimitRepository loanLimitRepository;

    private static final String EVENT_TYPE_HEADER = "eventType";
    private static final String EVENT_SOURCE_HEADER = "eventSource";
    private static final String TIMESTAMP_HEADER = "createTimestamp";
    private static final String EVENT_ID_HEADER = "eventId";
    private static final int EVENT_TYPE_VALUE = 234;
    private static final String EVENT_SOURCE_VALUE = "MS Limit";
    private static final String TOPIC = "limit.status.approved";

    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);

    public void sendLoanRequestApprovedStatus(EnrichStatusRequestDto enrichStatusRequestDto) {
        UUID requestId = enrichStatusRequestDto.getLoanRequestId();

        List<EnrichLoanRequestResponseDto> enrichedData =
                orchestratorFeignClient.enrichLoanRequest(List.of(requestId));

        EnrichLoanRequestResponseDto enriched = enrichedData.stream()
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException(
                        "Данные от оркестратора не получены для заявки: " + requestId));

        LoanLimit loanLimit = loanLimitRepository
                .findByLoanRequestId(requestId)
                .orElseThrow(() ->
                        new LimitNotFoundException("Лимит не найден для заявки: " + requestId));

        LoanRequestApprovedEventDto eventBody = LoanRequestApprovedEventDto.builder()
                .requestId(enriched.getRequestId())
                .nameClient(enriched.getNameClient())
                .clientId(enriched.getClientId())
                .mainRequestId(enriched.getMainRequestId())
                .status(enriched.getStatus())
                .approvedAmount(loanLimit.getApprovedAmount())
                .approvedTermMonths(loanLimit.getApprovedTermMonths())
                .email(enriched.getRecipient())
                .build();

        LoanRequestApprovedNotificationDto notificationDto =
                LoanRequestApprovedNotificationDto.builder()
                        .key(null)
                        .recipient(enriched.getRecipient())
                        .channel(NotificationChannel.EMAIL.getValue())
                        .body(eventBody)
                        .build();

        sendApprovedStatusMessage(notificationDto);
    }

    private void sendApprovedStatusMessage(LoanRequestApprovedNotificationDto notificationDto) {
        String timestamp = TIMESTAMP_FORMATTER.format(Instant.now());
        String eventId = UUID.randomUUID().toString();

        Message<LoanRequestApprovedNotificationDto> message = MessageBuilder.withPayload(
                        notificationDto)
                .setHeader(EVENT_TYPE_HEADER, EVENT_TYPE_VALUE)
                .setHeader(EVENT_SOURCE_HEADER, EVENT_SOURCE_VALUE)
                .setHeader(TIMESTAMP_HEADER, timestamp)
                .setHeader(EVENT_ID_HEADER, eventId.getBytes(StandardCharsets.UTF_8))
                .build();

        kafkaTemplate.send(message).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Ошибка отправки сообщения в топик {}: {}", TOPIC, ex.getMessage(), ex);
            } else {
                RecordMetadata rm = result.getRecordMetadata();
                log.info(
                        "Сообщение успешно отправлено: topic={}, partition={}, offset={}",
                        rm.topic(),
                        rm.partition(),
                        rm.offset());
            }
        });
    }
}
