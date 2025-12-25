package aston.lab.currentaccount.data.projection;

import aston.lab.currentaccount.data.constant.StatusTransaction;
import aston.lab.currentaccount.data.constant.TypeTransaction;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface TransactionStatementProjection {
    TypeTransaction getTypeTransactions();
    BigDecimal getAmountTransactions();
    OffsetDateTime getDateTransactions();
    StatusTransaction getStatus();
    String getDescription();
}
