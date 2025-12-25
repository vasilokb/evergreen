package aston.lab.currentaccount.util;

import aston.lab.currentaccount.dto.BankAccountsInfoWithFilteringRequestDto.SortByEnum;
import aston.lab.currentaccount.dto.BankAccountsInfoWithFilteringRequestDto.SortDirectionEnum;

@SuppressWarnings("unused")
public class EntityUtils {

    public static final class BankAccountFields {
        public static final String CURR_ACC_ID = "currAccId";
        public static final String CLIENT_ACCOUNT = "clientAccount";
        public static final String CURRENCY = "currency";
        public static final String BANK_DETAILS = "bankDetails";
        public static final String ACCOUNT_NUMBER = "accountNumber";
        public static final String OPEN_DATE = "openDate";
        public static final String CLOSE_DATE = "closeDate";
        public static final String BALANCE = "balance";
        public static final String TYPE_ACCOUNT = "typeAccount";
        public static final String STATUS = "status";
        public static final String MAIN_ACCOUNT = "mainAccount";
        public static final String SERVICE_FEE_PERCENT = "serviceFeePercent";
        public static final String TRANSACTIONS = "transactions";
    }

    public static final class ClientAccountFields {
        public static final String CLIENT_ID = "clientId";
        public static final String NAME_CLIENT = "nameClient";
        public static final String INN_CLIENT = "innClient";
        public static final String OGRN_CLIENT = "ogrnClient";
        public static final String OKVED_CLIENT = "okvedClient";
        public static final String BANK_ACCOUNTS = "bankAccounts";
    }

    public static final class BankDetailsFields {
        public static final String BANK_DETAILS_ID = "bankDetailsId";
        public static final String BANK_NAME = "bankName";
        public static final String ADDRESS = "address";
        public static final String BIC = "bic";
        public static final String KPP = "kpp";
        public static final String INN = "inn";
        public static final String SWIFT_CODE = "swiftCode";
    }

    public static final class CurrencyFields {
        public static final String CODE_CURRENCY = "codeCurrency";
        public static final String TITLE = "title";
    }

    public static final class PaymentOrderFields {
        public static final String PAYMENT_ORDER_ID = "paymentOrderId";
        public static final String ORDER_NUMBER = "orderNumber";
        public static final String DATE_ORDER = "dateOrder";
    }

    public static final class TransactionAccountFields {
        public static final String TRANSACTIONS_ID = "transactionsId";
        public static final String BANK_ACCOUNT = "bankAccount";
        public static final String PAYMENT_ORDER = "paymentOrder";
        public static final String TYPE_TRANSACTIONS = "typeTransactions";
        public static final String AMOUNT_TRANSACTIONS = "amountTransactions";
        public static final String DATE_TRANSACTIONS = "dateTransactions";
    }

    public static final class Pagination {
        public static final Integer DEFAULT_PAGE_NUMBER = 1;
        public static final Integer DEFAULT_PAGE_SIZE = 20;
        public static final SortByEnum DEFAULT_ACCOUNT_INFO_SORT_BY = SortByEnum.NAME_CLIENT;
        public static final SortDirectionEnum DEFAULT_SORT_DIRECTION = SortDirectionEnum.ASC;


    }
}

