package aston.lab.currentaccount.integration;

import aston.lab.currentaccount.config.properties.KafkaPropertiesHolder;
import aston.lab.currentaccount.data.constant.Status;
import aston.lab.currentaccount.data.constant.TypeAccount;
import aston.lab.currentaccount.data.constant.TypeTransaction;
import aston.lab.currentaccount.data.model.*;
import aston.lab.currentaccount.dto.PaymentTransferCompletedValue;
import aston.lab.currentaccount.dto.TransactionData;
import aston.lab.currentaccount.integration.kafka.producer.dto.DeleteAcceptDto;
import aston.lab.currentaccount.integration.kafka.producer.dto.StatusChangedNotificationDto;
import aston.lab.currentaccount.integration.kafka.producer.outbox.service.OutboxService;
import aston.lab.currentaccount.integration.kafka.producer.service.impl.KafkaSenderServiceOutboxImpl;
import aston.lab.currentaccount.service.mapper.KafkaMessageMapper;
import aston.lab.currentaccount.service.validator.ValidationService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unit-тесты для KafkaSenderServiceOutbox")
public class KafkaSenderServiceOutboxImplTest {
    /**=======================================dependencies==========================================*/

    @Spy
    private KafkaMessageMapper kafkaMessageMapper;

    @Mock
    private OutboxService outboxService;

    @Mock
    private KafkaPropertiesHolder properties;

    @Spy
    private ValidationService validationService;

    @InjectMocks
    private KafkaSenderServiceOutboxImpl kafkaSenderServiceOutbox;

    /**=======================================dependencies==========================================*/
    /**===========================================tests=============================================*/

    @Test
    @DisplayName("Успешная отправка сообщения о смене статуса")
    void sendStatusChangedMessageSuccess() {

        StatusChangedNotificationDto message = kafkaMessageMapper.toStatusChangedNotification(email, phoneNumber,body);

        doReturn(accountStatus).when(properties).getAccountStatusTopics();

        kafkaSenderServiceOutbox.sendStatusChangedMessage(correctAcc, body);

        verify(outboxService).prepareAndSaveToOutbox(message, statusActiveTopic);
    }

    @ParameterizedTest
    @MethodSource("provideNullDataSendStatusChangedMessage")
    @DisplayName("Попытка отправки сообщения null во входных параметрах")
    void sendStatusChangedMessageNullInArgumentsWaitingForIllegalArgumentException(BankAccount account, Map<String, String> body) {
        assertThrows(IllegalArgumentException.class, () -> kafkaSenderServiceOutbox.sendStatusChangedMessage(account, body));
    }

    @Test
    @DisplayName("Успешная отправка сообщения о перечислении средств на расчетный счет")
    void sendPaymentTransferCompletedToOutboxSuccess() {
        doReturn(paymentTransferCompletedTopic).when(properties).getPaymentTransferCompletedTopic();

        kafkaSenderServiceOutbox.sendPaymentTransferCompletedToOutbox(clientId, correctTrans, channel);

        verify(outboxService).prepareAndSaveToOutbox(paymentTransferCompletedValue,paymentTransferCompletedTopic);
    }

    @ParameterizedTest
    @MethodSource("provideNullDataSendPaymentTransferCompletedToOutbox")
    @DisplayName("Попытка отправки сообщения о перечислении средств на расчетный счет null на входе")
    void sendPaymentTransferCompletedToOutboxNullInParametersShouldThrowIllegalArgumentException(UUID id, TransactionData data, String channel) {
        assertThrows(IllegalArgumentException.class, () -> kafkaSenderServiceOutbox.sendPaymentTransferCompletedToOutbox(id, data, channel));
    }

    @Test
    @DisplayName("Отправка на согласование закрытия - успех")
    void sendDeleteAcceptToOutboxSuccess() {
        DeleteAcceptDto.Body body = new DeleteAcceptDto.Body();
        body.setAccountNumber(correctAcc.getAccountNumber());
        body.setDeleteManagerId(clientId);

        DeleteAcceptDto value = new DeleteAcceptDto();
        value.setBody(body);
        value.setChannel(channel);
        value.setPhoneNumber(phoneNumber);
        value.setRecipient(email);

        doReturn(deleteAcceptTopic).when(properties).getDeleteAcceptTopic();

        kafkaSenderServiceOutbox.sendDeleteAcceptToOutbox(correctAcc, clientId, channel);

        verify(outboxService).prepareAndSaveToOutbox(value, deleteAcceptTopic);
    }

    @ParameterizedTest
    @MethodSource("provideNullDataSendDeleteAcceptToOutbox")
    @DisplayName("Отправка на согласование закрытия - null в параметрах")
    void sendDeleteAcceptToOutboxNullInParametersShouldThrowIllegalArgumentException(BankAccount account, UUID clientId, String channel) {
        assertThrows(IllegalArgumentException.class, () -> kafkaSenderServiceOutbox.sendDeleteAcceptToOutbox(account, clientId, channel));
    }

    @Test
    @DisplayName("Уведомление о блокировке счета - успех")
    void sendStatusBlockedToOutboxSuccess() {
        Map <String, String> body = new HashMap<>();
        body.put("currAccId", correctBlockedAcc.getCurrAccId().toString());
        body.put("accountNumber", correctBlockedAcc.getAccountNumber());
        body.put("openDate", correctBlockedAcc.getOpenDate().toString());
        body.put("typeAccount", correctBlockedAcc.getTypeAccount().toString());
        body.put("status", correctBlockedAcc.getStatus().toString());

        StatusChangedNotificationDto value = new StatusChangedNotificationDto();
        value.setBody(body);
        value.setChannel(channel);
        value.setPhoneNumber(phoneNumber);
        value.setRecipient(email);

        doReturn(accountStatus).when(properties).getAccountStatusTopics();

        kafkaSenderServiceOutbox.sendStatusBlockedMessageToOutbox(correctBlockedAcc, channel);

        verify(outboxService).prepareAndSaveToOutbox(value, "BLOCKED");
    }

    @ParameterizedTest
    @MethodSource("provideNullDataSendStatusBlockedToOutbox")
    @DisplayName("Уведомление о блокировке счета - null в параметрах")
    void sendStatusBlockedToOutboxNullInParametersShouldThrowIllegalArgumentException(BankAccount account, String channel) {
        assertThrows(IllegalArgumentException.class, ()-> kafkaSenderServiceOutbox.sendStatusBlockedMessageToOutbox(account, channel));
    }

    @Test
    @DisplayName("Не будем пугать клиентов сообщениями если не заблокировали аккаунт")
    void sendStatusBlockedToOutboxShouldThrowIfNotBlocked(){
        assertThrows(IllegalArgumentException.class, ()-> kafkaSenderServiceOutbox.sendStatusBlockedMessageToOutbox(correctAcc, channel));
    }

    /**===========================================tests=============================================*/
    /**========================================data providers=======================================*/

    @BeforeAll
    static void fillTestCollections(){
        accountStatus.put(Status.ACTIVE, Status.ACTIVE.name());
        accountStatus.put(Status.BLOCKED, Status.BLOCKED.name());
        accountStatus.put(Status.CLOSED, Status.CLOSED.name());
        accountStatus.put(Status.AWAITING_CONFIRMATION, Status.AWAITING_CONFIRMATION.name());
        accountStatus.put(Status.UNDER_REVIEW, Status.UNDER_REVIEW.name());
        body.put("currAccId", correctAcc.getCurrAccId().toString());
        body.put("accountNumber", correctAcc.getAccountNumber());
        body.put("openDate", correctAcc.getOpenDate().toString());
        body.put("typeAccount", correctAcc.getTypeAccount().toString());
        body.put("status", correctAcc.getStatus().toString());
    }

    private static Stream<Arguments> provideNullDataSendStatusChangedMessage() {
        return Stream.of(
                Arguments.of(null, body),
                Arguments.of(correctAcc, null),
                Arguments.of(nullStatusAcc, body),
                Arguments.of(nullCurrAccIdAcc, body)
        );
    }

    private static Stream<Arguments> provideNullDataSendPaymentTransferCompletedToOutbox() {
        return Stream.of(
                Arguments.of(null, correctTrans, channel),
                Arguments.of(clientId, null, channel),
                Arguments.of(clientId, correctTrans, null),
                Arguments.of(clientId, nullIdTrans, channel),
                Arguments.of(clientId, nullTimestampTrans, channel),
                Arguments.of(clientId, nullTypeTrans, channel),
                Arguments.of(clientId, nullAmountTrans, channel),
                Arguments.of(clientId, nullCurrencyTrans, channel)
        );
    }

    private static Stream<Arguments> provideNullDataSendDeleteAcceptToOutbox() {
        return Stream.of(
                Arguments.of(null, clientId, channel),
                Arguments.of(correctAcc, null, channel),
                Arguments.of(correctAcc, clientId, null),
                Arguments.of(nullAccNumAcc, clientId, channel)
        );
    }

    private static Stream<Arguments> provideNullDataSendStatusBlockedToOutbox() {
        return Stream.of(
                Arguments.of(null, channel),
                Arguments.of(correctBlockedAcc, null),
                Arguments.of(nullCurrAccIdAcc, channel),
                Arguments.of(nullAccNumAcc, channel),
                Arguments.of(nullOpenDateAcc, channel),
                Arguments.of(nullTypeAcc, channel),
                Arguments.of(nullStatusAcc, channel)
        );
    }

    /**========================================data providers=======================================*/
    /**==========================================test data==========================================*/

    static Map <Status, String> accountStatus = new HashMap<>();
    static Map<String, String> body = new HashMap<>();
    static UUID clientId = UUID.randomUUID();
    static String channel = "email";
    String email = "temporary@stub.dev";
    String phoneNumber = "+71111111111";
    String paymentTransferCompletedTopic = "money-money-na-karmaney";
    String statusActiveTopic = "ACTIVE";
    String deleteAcceptTopic = "delete-accept-topic";

    static BankAccount correctAcc = new BankAccount(
            UUID.randomUUID(),
            new ClientAccount(),
            new Currency(),
            new BankDetails(),
            "12345678901234567890",
            OffsetDateTime.now(),
            null,
            BigDecimal.ZERO,
            TypeAccount.PAYMENT,
            Status.ACTIVE,
            false,
            new BigDecimal("0.01"),
            new ArrayList<TransactionAccount>(),
            new ClosureReason(1, "Ustal", "I hochet spatb"),
            false,
            OffsetDateTime.now()
    );

    static BankAccount nullStatusAcc = new BankAccount(
            UUID.randomUUID(),
            new ClientAccount(),
            new Currency(),
            new BankDetails(),
            "12345678901234567890",
            OffsetDateTime.now(),
            null,
            BigDecimal.ZERO,
            TypeAccount.PAYMENT,
            null,
            false,
            new BigDecimal("0.01"),
            new ArrayList<TransactionAccount>(),
            new ClosureReason(1, "Ustal", "I hochet spatb"),
            false,
            OffsetDateTime.now()
    );

    static BankAccount nullCurrAccIdAcc = new BankAccount(
            null,
            new ClientAccount(),
            new Currency(),
            new BankDetails(),
            "12345678901234567890",
            OffsetDateTime.now(),
            null,
            BigDecimal.ZERO,
            TypeAccount.PAYMENT,
            Status.ACTIVE,
            false,
            new BigDecimal("0.01"),
            new ArrayList<TransactionAccount>(),
            new ClosureReason(1, "Ustal", "I hochet spatb"),
            false,
            OffsetDateTime.now()
    );

    static BankAccount nullAccNumAcc = new BankAccount(
            UUID.randomUUID(),
            new ClientAccount(),
            new Currency(),
            new BankDetails(),
            null,
            OffsetDateTime.now(),
            null,
            BigDecimal.ZERO,
            TypeAccount.PAYMENT,
            Status.ACTIVE,
            false,
            new BigDecimal("0.01"),
            new ArrayList<TransactionAccount>(),
            new ClosureReason(1, "Ustal", "I hochet spatb"),
            false,
            OffsetDateTime.now()
    );

    static BankAccount correctBlockedAcc = new BankAccount(
            UUID.randomUUID(),
            new ClientAccount(),
            new Currency(),
            new BankDetails(),
            "12345678901234567890",
            OffsetDateTime.now(),
            null,
            BigDecimal.ZERO,
            TypeAccount.PAYMENT,
            Status.BLOCKED,
            false,
            new BigDecimal("0.01"),
            new ArrayList<TransactionAccount>(),
            new ClosureReason(1, "Ustal", "I hochet spatb"),
            false,
            OffsetDateTime.now()
    );

    static BankAccount nullOpenDateAcc = new BankAccount(
            UUID.randomUUID(),
            new ClientAccount(),
            new Currency(),
            new BankDetails(),
            "12345678901234567890",
            null,
            null,
            BigDecimal.ZERO,
            TypeAccount.PAYMENT,
            Status.ACTIVE,
            false,
            new BigDecimal("0.01"),
            new ArrayList<TransactionAccount>(),
            new ClosureReason(1, "Ustal", "I hochet spatb"),
            false,
            OffsetDateTime.now()
    );

    static BankAccount nullTypeAcc = new BankAccount(
            UUID.randomUUID(),
            new ClientAccount(),
            new Currency(),
            new BankDetails(),
            "12345678901234567890",
            OffsetDateTime.now(),
            null,
            BigDecimal.ZERO,
            null,
            Status.ACTIVE,
            false,
            new BigDecimal("0.01"),
            new ArrayList<TransactionAccount>(),
            new ClosureReason(1, "Ustal", "I hochet spatb"),
            false,
            OffsetDateTime.now()
    );

    static TransactionData correctTrans = new TransactionData(
            UUID.randomUUID(),
            BigDecimal.valueOf(1000000),
            "currency",
            OffsetDateTime.now(),
            TypeTransaction.DEBIT);

    static TransactionData nullAmountTrans = new TransactionData(
            UUID.randomUUID(),
            null,
            "currency",
            OffsetDateTime.now(),
            TypeTransaction.DEBIT);

    static TransactionData nullCurrencyTrans = new TransactionData(
            UUID.randomUUID(),
            BigDecimal.valueOf(1000000),
            null,
            OffsetDateTime.now(),
            TypeTransaction.DEBIT);

    static TransactionData nullTimestampTrans = new TransactionData(
            UUID.randomUUID(),
            BigDecimal.valueOf(1000000),
            "currency",
            null,
            TypeTransaction.DEBIT);

    static TransactionData nullTypeTrans = new TransactionData(
            UUID.randomUUID(),
            BigDecimal.valueOf(1000000),
            "currency",
            OffsetDateTime.now(),
            null);

    static TransactionData nullIdTrans = new TransactionData(
            null,
            BigDecimal.valueOf(1000000),
            "currency",
            OffsetDateTime.now(),
            TypeTransaction.DEBIT);

    PaymentTransferCompletedValue paymentTransferCompletedValue = new PaymentTransferCompletedValue(
            email,
            phoneNumber,
            channel,
            correctTrans
    );

    /**==========================================test data==========================================*/
}