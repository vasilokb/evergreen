package aston.lab.currentaccount.integration.kafka.producer.service.impl;

import aston.lab.currentaccount.config.properties.KafkaPropertiesHolder;
import aston.lab.currentaccount.data.constant.Status;
import aston.lab.currentaccount.integration.kafka.producer.dto.DeleteAcceptDto;
import aston.lab.currentaccount.integration.kafka.producer.dto.StatusChangedNotificationDto;
import aston.lab.currentaccount.integration.kafka.producer.outbox.service.OutboxService;
import aston.lab.currentaccount.integration.kafka.producer.service.KafkaSenderServiceOutbox;
import aston.lab.currentaccount.data.model.BankAccount;
import aston.lab.currentaccount.dto.PaymentTransferCompletedValue;
import aston.lab.currentaccount.dto.TransactionData;
import aston.lab.currentaccount.service.mapper.KafkaMessageMapper;
import aston.lab.currentaccount.service.validator.ValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
@Service
@Slf4j
public class KafkaSenderServiceOutboxImpl implements KafkaSenderServiceOutbox {

    private final ValidationService validator;
    private final KafkaMessageMapper kafkaMessageMapper;
    private final OutboxService outboxService;
    private final KafkaPropertiesHolder properties;
    
    public void sendStatusChangedMessage(BankAccount bankAccount, Map<String,String>body){
        validator.requireNotNullIllegalArgument(bankAccount, "bankAccount is null");
        validator.requireNotNullIllegalArgument(bankAccount.getStatus(), "bankAccountStatus is null");
        validator.requireNotNullIllegalArgument(bankAccount.getCurrAccId(), "bankAccountCurrAccId is null");
        validator.requireNotNullIllegalArgument(body, "body is null");
        /**==============================*/
        String email = "temporary@stub.dev";
        String phoneNumber = "+71111111111";
        /**==============================*/
        String topic = properties.getAccountStatusTopics().get(bankAccount.getStatus());
        StatusChangedNotificationDto message = kafkaMessageMapper.toStatusChangedNotification(email, phoneNumber, body);
        outboxService.prepareAndSaveToOutbox(message,topic);
    }

    public void sendPaymentTransferCompletedToOutbox(UUID clientId, TransactionData data, String channel){
        validator.requireNotNullIllegalArgument(clientId, "clientId is null");
        validator.requireNotNullIllegalArgument(channel, "channel is null");
        validator.validateData(data);
        /**==============================*/
        String email = "temporary@stub.dev";
        String phoneNumber = "+71111111111";
        /**==============================*/
        PaymentTransferCompletedValue value = new PaymentTransferCompletedValue(
                email,
                phoneNumber,
                channel,
                data
        );
        outboxService.prepareAndSaveToOutbox(value, properties.getPaymentTransferCompletedTopic());
    }

    public void sendDeleteAcceptToOutbox(BankAccount account, UUID deleteManagerId, String channel){
        validator.requireNotNullIllegalArgument(account, "account is null");
        validator.requireNotNullIllegalArgument(account.getAccountNumber(), "accountNumber is null");
        validator.requireNotNullIllegalArgument(deleteManagerId, "deleteManagerId is null");
        validator.requireNotNullIllegalArgument(channel, "channel is null");
        /**==============================*/
        String email = "temporary@stub.dev";
        String phoneNumber = "+71111111111";
        /**==============================*/
        DeleteAcceptDto.Body body = new DeleteAcceptDto.Body();
        body.setAccountNumber(account.getAccountNumber());
        body.setDeleteManagerId(deleteManagerId);

        DeleteAcceptDto value = new DeleteAcceptDto();
        value.setBody(body);
        value.setChannel(channel);
        value.setPhoneNumber(phoneNumber);
        value.setRecipient(email);

        outboxService.prepareAndSaveToOutbox(value, properties.getDeleteAcceptTopic());
    }

    public void sendStatusBlockedMessageToOutbox(BankAccount bankAccount, String channel){
        validator.requireNotNullIllegalArgument(bankAccount, "BankAccount cannot be null");
        validator.requireNotNullIllegalArgument(bankAccount.getCurrAccId(), "CurrAccId cannot be null");
        validator.requireNotNullIllegalArgument(bankAccount.getAccountNumber(), "AccountNumber cannot be null");
        validator.requireNotNullIllegalArgument(bankAccount.getOpenDate(), "OpenDate cannot be null");
        validator.requireNotNullIllegalArgument(bankAccount.getTypeAccount(), "TypeAccount cannot be null");
        validator.requireNotNullIllegalArgument(bankAccount.getStatus(), "Status cannot be null");
        validator.requireNotNullIllegalArgument(channel, "Channel cannot be null");
        if (bankAccount.getStatus() != Status.BLOCKED) {
            throw new IllegalArgumentException("Are you sure that account have been blocked?(Status != BLOCKED)");
        }
        /**==============================*/
        String email = "temporary@stub.dev";
        String phoneNumber = "+71111111111";
        /**==============================*/
        Map <String, String> body = new HashMap<>();
        body.put("currAccId", bankAccount.getCurrAccId().toString());
        body.put("accountNumber", bankAccount.getAccountNumber());
        body.put("openDate", bankAccount.getOpenDate().toString());
        body.put("typeAccount", bankAccount.getTypeAccount().toString());
        body.put("status", bankAccount.getStatus().toString());

        StatusChangedNotificationDto value = new StatusChangedNotificationDto();
        value.setBody(body);
        value.setChannel(channel);
        value.setPhoneNumber(phoneNumber);
        value.setRecipient(email);

        String topic = properties.getAccountStatusTopics().get(bankAccount.getStatus());

        outboxService.prepareAndSaveToOutbox(value, topic);
    }
}
/**==============================*/
//TODO: Вызов метода EP 9.7 для получения email, phoneNumber клиента
/*
        List<UUID> query = List.of(bankAccount.getClientAccount().getClientId());
        List<ProcessingClientDataDto> gotFromOrchestrator =
                processingChannelDataService.getClientsChannelData(query);
        if (gotFromOrchestrator.isEmpty()) {
            throw new EntityNotFoundException("Email, PhoneNumber not found"); //Точно ли здесь нужен ex? У нас будет происходить rollback предыдущего метода, который изменяет статус, например.
                                                                               //Возможно нужно использовать кастомный ex и noRollbackFor для него в @Transactional
        }
        String email = gotFromOrchestrator.get(0).getRecipientEmail().isBlank() ? "empty" : gotFromOrchestrator.get(0).getRecipientEmail();
        String phoneNumber = gotFromOrchestrator.get(0).getPhoneNumber().isBlank() ? "empty" : gotFromOrchestrator.get(0).getPhoneNumber();
*/
/**==============================*/