package aston.lab.currentaccount.integration.kafka.producer.service;

import aston.lab.currentaccount.data.model.BankAccount;
import aston.lab.currentaccount.dto.TransactionData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Map;
import java.util.UUID;

@Service
@Validated
public interface KafkaSenderServiceOutbox {

    /**
     * Основной метод для отправки сообщений об обновлении статуса в Outbox
     *
     * @param bankAccount аккаунт, в котором обновили статус
     * @param body данные для передачи
     */
    void sendStatusChangedMessage(
            @NotNull(message = "Параметр \"bankAccount\" не должен иметь значение null") @Valid BankAccount bankAccount,
            @NotNull(message = "Тело сообщения не должно иметь значение null") Map<String, String> body
    );

    /**
     * Kafka 9.7.1 - Отправка уведомления о перечислении средств на расчетный счет
     * Все поля - обязательны, в том числе в DTO TransactionData
     * @param clientId ИД клиента для запроса email, phoneNumber клиента
     * @param data {@link TransactionData} ДТО с необходимыми данными для сообщения
     * @param channel Способ связи
     */
    void sendPaymentTransferCompletedToOutbox(UUID clientId, TransactionData data, String channel);

    /**
     * Kafka 9.8.1 - Отправка сообщения о необходимости согласовать операцию закрытия расчётного счёта
     * @param account - закрываемый счет
     * @param deleteManagerId - UUID менеджера, отправляющего сообщение
     * @param channel Способ связи
     */
    void sendDeleteAcceptToOutbox(BankAccount account, UUID deleteManagerId, String channel);

    /**
     * Kafka 9.2.1 Уведомление об изменении статуса расчётного счёта на "Заблокирован" (Producer)
     * @param bankAccount Аккаунт заблокированный
     * @param channel Способ связи с клиентом
     */
    //TODO: Возможно стоит удалить. Для отправки по этому событию используется основной метод. Во втором параметре - маппер, который собирает мапу в зависимости от статуса
    void sendStatusBlockedMessageToOutbox(BankAccount bankAccount, String channel);
    
}