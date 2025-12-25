package aston.lab.loanrequest.data.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Getter
@Slf4j
public enum Purpose {
    WORKING_CAPITAL("Пополнение оборотных средств"),
    BUSINESS_EXPANSION("Расширение бизнеса"),
    REFINANCING("Рефинансирование"),
    EQUIPMENT_PURCHASE("Покупка оборудования"),
    CONTRACT_44_FZ("Исполнение контракта 44-ФЗ"),
    CONTRACT_223_FZ("Исполнение контракта 223-ФЗ");

    private final String description;

    @JsonCreator
    public static Purpose fromValue(String value) {
        log.info(value);
        for (Purpose purpose : Purpose.values()) {
            if (purpose.description.equalsIgnoreCase(value)) {
                return purpose;
            }
        }
        throw new IllegalArgumentException("Неизвестная цель: " + value);
    }
}
