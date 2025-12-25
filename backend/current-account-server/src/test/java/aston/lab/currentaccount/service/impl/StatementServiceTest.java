package aston.lab.currentaccount.service.impl;

import aston.lab.currentaccount.data.projection.AccountDetailsForStatementProjection;
import aston.lab.currentaccount.data.projection.TransactionStatementProjection;
import aston.lab.currentaccount.data.repository.BankAccountRepository;
import aston.lab.currentaccount.data.repository.TransactionAccountRepository;
import aston.lab.currentaccount.exception.NotFoundException;
import aston.lab.currentaccount.exception.StatementPeriodException;
import aston.lab.currentaccount.service.statement.StatementGeneratorContext;
import aston.lab.currentaccount.service.statement.StatementGeneratorStrategy;
import aston.lab.currentaccount.service.statement.StatementResponse;
import aston.lab.currentaccount.service.statement.StatementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatementServiceTest {

    @Mock
    private BankAccountRepository bankAccountRepository;

    @Mock
    private TransactionAccountRepository transactionAccountRepository;

    @Mock
    private StatementGeneratorContext generatorContext;

    @Mock
    private StatementGeneratorStrategy generatorStrategy;

    @InjectMocks
    private StatementService statementService;

    private final String ACCOUNT_NUMBER = "1234567890";
    private final LocalDate DATE_FROM = LocalDate.of(2024, 1, 1);
    private final LocalDate DATE_TO = LocalDate.of(2024, 1, 31);
    private final String ACCEPT_HEADER_PDF = "application/pdf";
    private final String ACCEPT_HEADER_UNSUPPORTED = "application/unsupported";

    private AccountDetailsForStatementProjection accountDetails;
    private List<TransactionStatementProjection> transactions;

    @BeforeEach
    void setUp() {
        accountDetails = mock(AccountDetailsForStatementProjection.class);
        TransactionStatementProjection transaction = mock(TransactionStatementProjection.class);
        transactions = List.of(transaction);
    }

    @Test
    void generateStatement_ValidParameters_ReturnsStatementResponse() {

        when(bankAccountRepository.findBankAccountDetailsForStatement(ACCOUNT_NUMBER))
                .thenReturn(Optional.of(accountDetails));
        when(transactionAccountRepository.findTransactionsForStatement(
                eq(ACCOUNT_NUMBER), any(OffsetDateTime.class), any(OffsetDateTime.class)))
                .thenReturn(transactions);
        when(generatorContext.getStrategy(ACCEPT_HEADER_PDF)).thenReturn(generatorStrategy);
        when(generatorStrategy.generate(accountDetails, transactions)).thenReturn(new byte[]{1, 2, 3});
        when(generatorStrategy.getContentType()).thenReturn(MediaType.APPLICATION_PDF);
        when(generatorStrategy.getFileExtension()).thenReturn("pdf");

        StatementResponse response = statementService.generateStatement(
                ACCOUNT_NUMBER, DATE_FROM, DATE_TO, ACCEPT_HEADER_PDF);

        assertNotNull(response);
        assertNotNull(response.getResource());
        assertInstanceOf(ByteArrayResource.class, response.getResource());
        assertEquals(MediaType.APPLICATION_PDF, response.getContentType());
        assertTrue(response.getContentDisposition().contains("statement_1234567890.pdf"));

        verify(bankAccountRepository).findBankAccountDetailsForStatement(ACCOUNT_NUMBER);
        verify(transactionAccountRepository).findTransactionsForStatement(
                eq(ACCOUNT_NUMBER), any(OffsetDateTime.class), any(OffsetDateTime.class));
        verify(generatorContext).getStrategy(ACCEPT_HEADER_PDF);
        verify(generatorStrategy).generate(accountDetails, transactions);
    }

    @Test
    void generateStatement_DateFromAfterDateTo_ThrowsStatementPeriodException() {

        LocalDate invalidDateFrom = DATE_TO;
        LocalDate invalidDateTo = DATE_FROM;

        StatementPeriodException exception = assertThrows(StatementPeriodException.class, () ->
                statementService.generateStatement(ACCOUNT_NUMBER, invalidDateFrom, invalidDateTo, ACCEPT_HEADER_PDF));

        assertEquals("Пользователь неверно указал период выписки", exception.getMessage());

        verifyNoInteractions(bankAccountRepository);
        verifyNoInteractions(transactionAccountRepository);
        verifyNoInteractions(generatorContext);
    }

    @Test
    void generateStatement_AccountNotFound_ThrowsNotFoundException() {

        when(bankAccountRepository.findBankAccountDetailsForStatement(ACCOUNT_NUMBER))
                .thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                statementService.generateStatement(ACCOUNT_NUMBER, DATE_FROM, DATE_TO, ACCEPT_HEADER_PDF));

        assertEquals("Не найден аккаунт с номером: " + ACCOUNT_NUMBER, exception.getMessage());

        verify(bankAccountRepository).findBankAccountDetailsForStatement(ACCOUNT_NUMBER);
        verifyNoInteractions(transactionAccountRepository);
        verifyNoInteractions(generatorContext);
    }

    @Test
    void generateStatement_UnsupportedFormat_ThrowsIllegalArgumentException() {

        when(bankAccountRepository.findBankAccountDetailsForStatement(ACCOUNT_NUMBER))
                .thenReturn(Optional.of(accountDetails));
        when(transactionAccountRepository.findTransactionsForStatement(
                eq(ACCOUNT_NUMBER), any(OffsetDateTime.class), any(OffsetDateTime.class)))
                .thenReturn(transactions);
        when(generatorContext.getStrategy(ACCEPT_HEADER_UNSUPPORTED))
                .thenThrow(new IllegalArgumentException("Unsupported format: " + ACCEPT_HEADER_UNSUPPORTED));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                statementService.generateStatement(ACCOUNT_NUMBER, DATE_FROM, DATE_TO, ACCEPT_HEADER_UNSUPPORTED));

        assertTrue(exception.getMessage().contains("Unsupported format: " + ACCEPT_HEADER_UNSUPPORTED));

        verify(bankAccountRepository).findBankAccountDetailsForStatement(ACCOUNT_NUMBER);
        verify(transactionAccountRepository).findTransactionsForStatement(
                eq(ACCOUNT_NUMBER), any(OffsetDateTime.class), any(OffsetDateTime.class));
        verify(generatorContext).getStrategy(ACCEPT_HEADER_UNSUPPORTED);
    }

    @Test
    void generateStatement_EmptyTransactions_Success() {

        when(bankAccountRepository.findBankAccountDetailsForStatement(ACCOUNT_NUMBER))
                .thenReturn(Optional.of(accountDetails));
        when(transactionAccountRepository.findTransactionsForStatement(
                eq(ACCOUNT_NUMBER), any(OffsetDateTime.class), any(OffsetDateTime.class)))
                .thenReturn(List.of());
        when(generatorContext.getStrategy(ACCEPT_HEADER_PDF)).thenReturn(generatorStrategy);
        when(generatorStrategy.generate(accountDetails, List.of())).thenReturn(new byte[]{1, 2, 3});
        when(generatorStrategy.getContentType()).thenReturn(MediaType.APPLICATION_PDF);
        when(generatorStrategy.getFileExtension()).thenReturn("pdf");

        StatementResponse response = statementService.generateStatement(
                ACCOUNT_NUMBER, DATE_FROM, DATE_TO, ACCEPT_HEADER_PDF);

        assertNotNull(response);
        verify(generatorStrategy).generate(accountDetails, List.of());
    }
}