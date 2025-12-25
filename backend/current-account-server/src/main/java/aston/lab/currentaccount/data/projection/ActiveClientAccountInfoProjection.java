package aston.lab.currentaccount.data.projection;

import aston.lab.currentaccount.data.constant.TypeAccount;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface ActiveClientAccountInfoProjection {
    UUID getCurrAccId();

    String getAccountNumber();

    TypeAccount getTypeAccount();

    String getBalance();

    OffsetDateTime getOpenDate();
}
