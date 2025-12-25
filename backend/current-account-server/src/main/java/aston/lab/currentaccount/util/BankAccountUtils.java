package aston.lab.currentaccount.util;

import aston.lab.currentaccount.data.model.BankAccount;
import lombok.experimental.UtilityClass;

@UtilityClass
public class BankAccountUtils {

    public static String createBankAccountNumber(
            Integer legalStatus, Integer openPurpose, Integer accountCurrency,
            Integer unitCode, String bic, Integer accountNumberSeq) {

        String legalStatusStr = String.format("%03d", legalStatus);
        String openPurposeStr = String.format("%02d", openPurpose);
        String accountCurrencyStr = String.format("%03d", accountCurrency);
        String unitCodeStr = String.format("%04d", unitCode);
        String accountSequenceStr = String.format("%07d", accountNumberSeq);
        int k = 0;
        int[] weights = {7, 1, 3, 7, 1, 3, 7, 1, 3, 7, 1, 3, 7, 1, 3, 7, 1, 3, 7, 1, 3, 7, 1};
        String numberToCalcK = bic.substring(bic.length() - 3)
                + legalStatusStr + openPurposeStr + accountCurrencyStr + k + unitCodeStr + accountSequenceStr;
        for (int i = 0; i < weights.length; ++i)
            k += Character.getNumericValue(numberToCalcK.charAt(i)) * weights[i] % 10;
        k = (k % 10) * 3 % 10;
        return legalStatusStr + openPurposeStr + accountCurrencyStr + k + unitCodeStr + accountSequenceStr;
    }

    public String buildStatusMessage(BankAccount bankAccount) {
        return switch (bankAccount.getStatus()) {
            case ACTIVE -> "Счет успешно разблокирован";
            case BLOCKED -> "Счет успешно заблокирован";
            default -> "Статус счета не обновлен";
        };
    }
}
