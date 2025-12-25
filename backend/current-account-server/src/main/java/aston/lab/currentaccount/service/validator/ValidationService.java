package aston.lab.currentaccount.service.validator;

import aston.lab.currentaccount.data.model.BankAccount;
import aston.lab.currentaccount.dto.BankAccountsInfoWithFilteringRequestDto;
import aston.lab.currentaccount.dto.TransactionData;
import aston.lab.currentaccount.exception.MissingFilterParameterException;
import aston.lab.currentaccount.util.EntityUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.stream.Stream;

@Service
public class ValidationService{
    public void validateFilters(BankAccountsInfoWithFilteringRequestDto filters) {
        boolean isAllNull =  Stream.of(
                filters.getNameClient(),
                filters.getInnClient(),
                filters.getAccountNumber(),
                filters.getTypeAccount(),
                filters.getStatus(),
                filters.getOpeningDateFrom(),
                filters.getOpeningDateTo(),
                filters.getClosingDateFrom(),
                filters.getClosingDateTo()
        ).allMatch(Objects::isNull);

        if (isAllNull) {
            throw new MissingFilterParameterException("Укажите хотя бы один из параметров поиска");
        }

        if (filters.getPageNumber() == null) {
            filters.setPageNumber(EntityUtils.Pagination.DEFAULT_PAGE_NUMBER);
        }
        if (filters.getSortBy() == null) {
            filters.setSortBy(EntityUtils.Pagination.DEFAULT_ACCOUNT_INFO_SORT_BY);
        }
        if (filters.getSortDirection() == null) {
            filters.setSortDirection(EntityUtils.Pagination.DEFAULT_SORT_DIRECTION);
        }
    }

    public void validateData(TransactionData data) {
        requireNotNullIllegalArgument(data, "data is null");
        requireNotNullIllegalArgument(data.getTransactionId(), "transactionId is null");
        requireNotNullIllegalArgument(data.getAmount(), "amount is null");
        requireNotNullIllegalArgument(data.getCurrency(), "currency is null");
        requireNotNullIllegalArgument(data.getTransactionTimestamp(), "dateTransactions is null");
        requireNotNullIllegalArgument(data.getTypeTransaction(), "typeTransaction is null");
    }

    public <T> void requireNotNullIllegalArgument(T obj, String message) {
        if (obj == null) {
            throw new IllegalArgumentException(message);
        }
    }

}
