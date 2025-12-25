package aston.lab.currentaccount.data.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Getter
@AllArgsConstructor
@Slf4j
public enum Status {
    ACTIVE,
    BLOCKED,
    CLOSED,
    AWAITING_CONFIRMATION,
    UNDER_REVIEW
}
