package aston.lab.currentaccount.service.mapper;

import aston.lab.currentaccount.data.model.BankAccount;
import aston.lab.currentaccount.exception.UnexpectedStatusException;
import aston.lab.currentaccount.integration.kafka.producer.dto.StatusChangedNotificationDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.HashMap;
import java.util.Map;

import static aston.lab.currentaccount.util.DateTimeFormatUtils.offsetDateTimeToString;

@Mapper(componentModel = "spring")
public interface KafkaMessageMapper {

    @Mapping(target = "recipient", source = "email")
    @Mapping(target = "phoneNumber", source = "phoneNumber")
    @Mapping(target = "channel", constant = "email")
    @Mapping(target = "body", source = "body")
    StatusChangedNotificationDto toStatusChangedNotification(String email, String phoneNumber, Map<String, String> body);

    default Map<String, String> getBodyFrom(BankAccount bankAccount){
        Map<String, String> body = new HashMap<>();
        body.put("currAccId", bankAccount.getCurrAccId().toString());
        body.put("accountNumber", bankAccount.getAccountNumber());
        body.put("status", bankAccount.getStatus().toString());

        switch (bankAccount.getStatus()) {
            case ACTIVE, UNDER_REVIEW, BLOCKED ->
            {
                body.put("openDate", offsetDateTimeToString(bankAccount.getOpenDate()));
                body.put("typeAccount", bankAccount.getTypeAccount().toString());
            }
            case CLOSED, AWAITING_CONFIRMATION ->
                body.put("nameClient", bankAccount.getClientAccount().getNameClient());
            default -> throw new UnexpectedStatusException("Unknown status: " + bankAccount.getStatus());
        }
        return body;
    }

}