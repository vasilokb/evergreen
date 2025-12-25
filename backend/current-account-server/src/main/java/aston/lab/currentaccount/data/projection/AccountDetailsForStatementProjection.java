package aston.lab.currentaccount.data.projection;

import java.math.BigDecimal;
import aston.lab.currentaccount.data.constant.TypeAccount;

public interface AccountDetailsForStatementProjection {
    String getBankName();
    String getAccountNumber();
    TypeAccount getTypeAccount();
    String getNameClient();
    String getInnClient();
    BigDecimal getBalance();
}
