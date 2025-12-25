package aston.lab.currentaccount.service.statement;

import aston.lab.currentaccount.data.projection.AccountDetailsForStatementProjection;
import aston.lab.currentaccount.data.projection.TransactionStatementProjection;
import aston.lab.currentaccount.data.repository.BankAccountRepository;
import aston.lab.currentaccount.data.repository.TransactionAccountRepository;
import aston.lab.currentaccount.exception.NotFoundException;
import aston.lab.currentaccount.exception.StatementPeriodException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatementService {

    private final BankAccountRepository bankAccountRepository;
    private final TransactionAccountRepository transactionAccountRepository;
    private final StatementGeneratorContext generatorContext;

    public StatementResponse generateStatement(String accountNumber,
                                               LocalDate dateFrom,
                                               LocalDate dateTo,
                                               String acceptHeader) {

        if(accountNumber == null) {
            throw new IllegalArgumentException("Не был передан номер счета");
        }
        if(dateFrom == null || dateTo == null) {
            throw new StatementPeriodException("Пользователь не указал дату начала или конца выписки");
        }
        if (dateFrom.isAfter(dateTo)) {
            throw new StatementPeriodException("Пользователь неверно указал период выписки");
        }

        OffsetDateTime startDateTime = dateFrom.atStartOfDay().atOffset(ZoneOffset.UTC);
        OffsetDateTime endDateTime = dateTo.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC);

        AccountDetailsForStatementProjection accountDetails = bankAccountRepository
                .findBankAccountDetailsForStatement(accountNumber)
                .orElseThrow(() -> new NotFoundException("Не найден аккаунт с номером: " + accountNumber));

        List<TransactionStatementProjection> transactions = transactionAccountRepository
                .findTransactionsForStatement(
                        accountNumber,
                        startDateTime,
                        endDateTime
                );

        StatementGeneratorStrategy strategy = generatorContext.getStrategy(acceptHeader);

        byte[] content = strategy.generate(accountDetails, transactions);

        return StatementResponse.builder()
                .resource(new ByteArrayResource(content))
                .contentType(strategy.getContentType())
                .contentDisposition(
                        "inline; filename=\"statement_" + accountNumber + "." + strategy.getFileExtension() + "\""
                )
                .build();
    }
}


