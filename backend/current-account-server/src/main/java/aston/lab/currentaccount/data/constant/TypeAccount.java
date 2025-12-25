package aston.lab.currentaccount.data.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Getter
@AllArgsConstructor
@Slf4j
public enum TypeAccount {
    PAYMENT,
    CREDIT,
    TRANSIT,
    ACCOUNT_FOR_OVERDUE_DEBTS
}
