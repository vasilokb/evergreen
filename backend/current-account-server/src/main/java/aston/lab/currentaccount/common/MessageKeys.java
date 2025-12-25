package aston.lab.currentaccount.common;

public final class MessageKeys {

    private MessageKeys() {
        // Приватный конструктор, чтобы нельзя было создать экземпляр
    }

    // Ошибки (Errors)
    public static final String ERROR_CURRENCY_NOT_FOUND = "error.currency.not.found";
    public static final String ERROR_CLIENT_NOT_FOUND = "error.client.not.found";
    public static final String ERROR_ACCOUNT_NOT_FOUND = "error.account.not.found";
    public static final String ERROR_BANK_DETAILS_NOT_FOUND = "error.bank.details.not.found";
    public static final String ERROR_ACCOUNT_NOT_FOUND_BY_ID = "error.account.not.found.by.id";
    public static final String ERROR_CLIENT_ACCOUNT_NOT_FOUND = "error.client.account.not.found";
    public static final String ERROR_CLIENT_NOT_FOUND_BY_CUR_ACC_ID = "error.client.not.found.by.cur.acc.id";
    public static final String ERROR_CLIENT_NOT_FOUND_BY_ID = "error.client.not.found.by.id";

    // Статус и конфликты
    public static final String ERROR_ACCOUNT_STATUS_INVALID = "error.account.status.invalid";
    public static final String ERROR_ACCOUNT_CLOSE_STATUS_INVALID = "error.account.close.status.invalid";
    public static final String ERROR_ACCOUNT_CLOSE_HAS_BALANCE = "error.account.close.has.balance";
    public static final String ERROR_ACCOUNT_CLOSE_HAS_DEBT = "error.account.close.has.debt";
    public static final String ERROR_ACCOUNT_STATUS_CONFLICT = "error.account.status.conflict";
    public static final String ERROR_ACCOUNT_NOT_UNDER_REVIEW = "error.account.not.under.review";
    public static final String ERROR_ACCOUNT_REQUEST_INVALID = "error.account.request.invalid";

    // Валидация
    public static final String ERROR_VALIDATION_DATE_INVALID = "error.validation.date.invalid";
    public static final String ERROR_VALIDATION_FAILED = "error.validation.failed";

    // Общие ошибки запросов
    public static final String ERROR_BAD_REQUEST = "error.bad.request";
    public static final String ERROR_NOT_FOUND_GENERAL = "error.not.found.general";
    public static final String ERROR_SERVER_INTERNAL = "error.server.internal";
    public static final String ERROR_EXTERNAL_SERVICE = "error.external.service";

    // Статусы клиентов
    public static final String ERROR_CLIENT_STATUS_CHANGE_FORBIDDEN = "error.client.status.change.forbidden";

    // Периоды выписок
    public static final String ERROR_STATEMENT_PERIOD_INVALID = "error.statement.period.invalid";

    // Успешные операции (Success)
    public static final String SUCCESS_ACCOUNT_CREATED = "success.account.created";
    public static final String SUCCESS_ACCOUNT_CLOSED = "success.account.closed";
    public static final String SUCCESS_ACCOUNT_BLOCKED = "success.account.blocked";
    public static final String SUCCESS_ACCOUNT_UNBLOCKED = "success.account.unblocked";
    public static final String SUCCESS_ACCOUNT_MAIN_ASSIGNED = "success.account.main.assigned";
    public static final String SUCCESS_DATA_CHANGED = "success.data.changed";
    public static final String SUCCESS_OPERATION_COMPLETED = "success.operation.completed";

    // Логирование (Log)
    public static final String LOG_ELEMENT_NOT_FOUND = "log.element.not.found";
    public static final String LOG_CONFLICT_STATUS = "log.conflict.status";
    public static final String LOG_FEIGN_ERROR = "log.feign.error";
}
