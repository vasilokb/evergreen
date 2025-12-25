package aston.lab.limitserver.integration.kafka.producer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.doReturn;

import aston.lab.limitserver.config.KafkaProducerProperties;
import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.integration.AbstractIntegrationTest;
import aston.lab.limitserver.integration.kafka.constant.NotificationChannel;
import aston.lab.limitserver.integration.kafka.dto.ExpirationNotificationDto;
import aston.lab.limitserver.integration.orchestrator.dto.response.LimitWithClientInfoResponseDto;
import aston.lab.limitserver.integration.orchestrator.service.OrchestratorService;
import aston.lab.limitserver.service.NotificationService;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

class ExpirationNotificationServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private NotificationService notificationService;

    @MockitoBean
    private OrchestratorService orchestratorService;

    @Autowired
    private KafkaProducerProperties producerProperties;

    private KafkaConsumer<String, ExpirationNotificationDto> consumer;

    private static final String RECIPIENT = "test@test.ru";

    private LoanLimit loanLimit;
    private LimitWithClientInfoResponseDto expectedDto;

    @BeforeEach
    void setUp() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, producerProperties.bootstrapServers());
        configs.put(ConsumerConfig.GROUP_ID_CONFIG, "test-group");
        configs.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        configs.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        configs.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        configs.put(JsonDeserializer.VALUE_DEFAULT_TYPE, ExpirationNotificationDto.class);
        configs.put(
                JsonDeserializer.TRUSTED_PACKAGES, "aston.lab.limitserver.integration.kafka.dto");

        consumer = new KafkaConsumer<>(configs);
        consumer.subscribe(
                List.of(producerProperties.producer().topics().expirationNotifications()));

        loanLimit = LoanLimit.builder()
                .loanRequestId(UUID.randomUUID())
                .decisionValidUntil(OffsetDateTime.now())
                .build();

        expectedDto = LimitWithClientInfoResponseDto.builder()
                .recipient("test@test.ru")
                .requestId(UUID.randomUUID())
                .mainRequestId(12423532454L)
                .nameClient("OOO Limit")
                .status("Approved")
                .decisionValidUntil(OffsetDateTime.now())
                .build();
    }

    @AfterEach
    void tearDown() {
        if (consumer != null) {
            consumer.close();
        }
    }

    @Test
    @DisplayName("Отправка сообщения")
    void shouldSendMessageToKafka() {
        doReturn(List.of(expectedDto)).when(orchestratorService).getClientInfo(List.of(loanLimit));
        notificationService.sendNotification(List.of(loanLimit));

        ConsumerRecords<String, ExpirationNotificationDto> kafkaRecords =
                consumer.poll(Duration.ofSeconds(3));
        assertEquals(1, kafkaRecords.count());
    }

    @Test
    @DisplayName("Отправка валидных данных")
    void shouldSendMessageWithCorrectData() {
        doReturn(List.of(expectedDto)).when(orchestratorService).getClientInfo(List.of(loanLimit));
        notificationService.sendNotification(List.of(loanLimit));

        ConsumerRecords<String, ExpirationNotificationDto> kafkaRecords =
                consumer.poll(Duration.ofSeconds(3));

        assertEquals(1, kafkaRecords.count());

        ExpirationNotificationDto actualMessage = kafkaRecords.iterator().next().value();

        assertEquals(expectedDto.getRequestId().toString(), actualMessage.body().getRequestId());
        assertEquals(
                expectedDto.getMainRequestId().toString(), actualMessage.body().getMainRequestId());
        assertEquals(expectedDto.getNameClient(), actualMessage.body().getNameClient());
        assertEquals(expectedDto.getStatus(), actualMessage.body().getStatus());
        assertEquals(
                expectedDto.getDecisionValidUntil().toString(),
                actualMessage.body().getDecisionValidUntil());
    }

    @Test
    @DisplayName("Отправка сообщения в корректный топик")
    void shouldSendMessageToCorrectTopic() {
        doReturn(List.of(expectedDto)).when(orchestratorService).getClientInfo(List.of(loanLimit));
        notificationService.sendNotification(List.of(loanLimit));

        ConsumerRecords<String, ExpirationNotificationDto> kafkaRecords =
                consumer.poll(Duration.ofSeconds(3));
        assertFalse(kafkaRecords.isEmpty());

        ConsumerRecord<String, ExpirationNotificationDto> consumedRecord =
                kafkaRecords.iterator().next();
        assertEquals(
                producerProperties.producer().topics().expirationNotifications(),
                consumedRecord.topic());
    }

    @Test
    @DisplayName("Обработка нескольких сообщений")
    void shouldHandleMultipleMessages() {
        UUID uuid = UUID.randomUUID();

        LimitWithClientInfoResponseDto expectedDto1 = expectedDto;
        expectedDto1.setRequestId(uuid);

        LoanLimit loanLimit1 = new LoanLimit();
        loanLimit1.setLoanRequestId(uuid);

        doReturn(List.of(expectedDto, expectedDto1))
                .when(orchestratorService)
                .getClientInfo(List.of(loanLimit, loanLimit1));
        notificationService.sendNotification(List.of(loanLimit, loanLimit1));

        ConsumerRecords<String, ExpirationNotificationDto> consumedRecord =
                consumer.poll(Duration.ofSeconds(3));
        assertEquals(2, consumedRecord.count());
    }

    @Test
    @DisplayName("Проверка наличие обязательных полей в сообщении")
    void shouldSendMessageWithAllRequiredFields() {
        doReturn(List.of(expectedDto)).when(orchestratorService).getClientInfo(List.of(loanLimit));
        notificationService.sendNotification(List.of(loanLimit));

        ConsumerRecords<String, ExpirationNotificationDto> kafkaRecords =
                consumer.poll(Duration.ofSeconds(3));
        ExpirationNotificationDto actualMessage = kafkaRecords.iterator().next().value();

        assertNotNull(actualMessage.body());
        assertNotNull(actualMessage.channel());
        assertNotNull(actualMessage.recipient());

        assertThat(actualMessage.recipient()).isEqualTo(RECIPIENT);
        assertThat(actualMessage.channel()).isEqualTo(NotificationChannel.EMAIL.getValue());
    }
}
