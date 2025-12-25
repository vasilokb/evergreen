package aston.lab.limitserver.integration.kafka.producer;

import aston.lab.limitserver.config.KafkaProducerProperties;
import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.integration.kafka.constant.NotificationChannel;
import aston.lab.limitserver.integration.kafka.dto.ExpirationMessageDto;
import aston.lab.limitserver.integration.kafka.dto.ExpirationNotificationDto;
import aston.lab.limitserver.integration.orchestrator.dto.response.LimitWithClientInfoResponseDto;
import aston.lab.limitserver.integration.orchestrator.service.OrchestratorService;
import aston.lab.limitserver.service.NotificationService;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpirationNotificationServiceImpl implements NotificationService {

    private final KafkaTemplate<String, ExpirationNotificationDto> kafkaTemplate;

    private final KafkaProducerProperties kafkaProperties;

    private final OrchestratorService orchestratorService;

    private static final String NOTIFICATION_ID = "notificationId";
    private static final String TIMESTAMP = "createTimestamp";
    private static final String SERVICE_SOURCE = "serviceSource";

    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Override
    public void sendNotification(List<LoanLimit> loanLimitList) {
        List<LimitWithClientInfoResponseDto> clientInfoResponseDtoList =
                orchestratorService.getClientInfo(loanLimitList);

        for (LimitWithClientInfoResponseDto expirationDto : clientInfoResponseDtoList) {
            ExpirationMessageDto body = ExpirationMessageDto.builder()
                    .requestId(expirationDto.getRequestId().toString())
                    .mainRequestId(expirationDto.getMainRequestId().toString())
                    .nameClient(expirationDto.getNameClient())
                    .status(expirationDto.getStatus())
                    .decisionValidUntil(expirationDto.getDecisionValidUntil().toString())
                    .build();

            ExpirationNotificationDto notificationDto = new ExpirationNotificationDto(
                    null, expirationDto.getRecipient(), NotificationChannel.EMAIL.getValue(), body);

            sendExpirationNotification(notificationDto);
        }
    }

    private void sendExpirationNotification(ExpirationNotificationDto notificationDto) {
        String notificationId = UUID.randomUUID().toString();
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);

        Message<ExpirationNotificationDto> message = MessageBuilder.withPayload(notificationDto)
                .setHeader(NOTIFICATION_ID, notificationId.getBytes(StandardCharsets.UTF_8))
                .setHeader(TIMESTAMP, timestamp.getBytes(StandardCharsets.UTF_8))
                .setHeader(
                        SERVICE_SOURCE,
                        kafkaProperties.producer().serviceSource().getBytes())
                .build();

        kafkaTemplate.send(message).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Ошибка отправки сообщения: {}", ex.getMessage(), ex);
            } else {
                RecordMetadata rm = result.getRecordMetadata();
                log.info(
                        "Сообщение успешно отправлено topic={}, partition={}, offset={}",
                        rm.topic(),
                        rm.partition(),
                        rm.offset());
            }
        });
    }
}
