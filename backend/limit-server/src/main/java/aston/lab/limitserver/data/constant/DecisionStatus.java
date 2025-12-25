package aston.lab.limitserver.data.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DecisionStatus {
    APPROVED("Одобрен"),
    REJECTED("Отклонён"),
    PRE_APPROVED("Предварительно одобрен");

    private final String value;
}
