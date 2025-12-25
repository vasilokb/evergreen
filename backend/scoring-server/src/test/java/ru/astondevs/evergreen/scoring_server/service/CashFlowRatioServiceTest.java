package ru.astondevs.evergreen.scoring_server.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.astondevs.evergreen.scoring_server.controller.feign.GatewayCurrentAccountClient;
import ru.astondevs.evergreen.scoring_server.data.model.AccountDate;
import ru.astondevs.evergreen.scoring_server.data.model.AccountHistory;
import ru.astondevs.evergreen.scoring_server.data.repository.AccountHistoryRepository;
import ru.astondevs.evergreen.scoring_server.dto.AccountHistoryWithDateDto;
import ru.astondevs.evergreen.scoring_server.dto.response.CurrentAccountCashFlowRatioResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.service.impl.CashFlowRatioServiceImpl;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CashFlowRatioServiceTest {

    @Mock
    private GatewayCurrentAccountClient gatewayCurrentAccountClient;

    @Mock
    private AccountHistoryRepository accountHistoryRepository;

    @InjectMocks
    private CashFlowRatioServiceImpl cashFlowRatioService;

    private UUID clientId;
    private AccountHistory accountHistory;
    private AccountDate accountDate;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        clientId = UUID.randomUUID();

        accountHistory = new AccountHistory();
        accountHistory.setOpeningDate(LocalDateTime.now().minusDays(400)); // > 365 дней

        accountDate = new AccountDate();
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    @Test
    void getCashFlowRatio_success_caseOver365Days() {
        CurrentAccountCashFlowRatioResponseDto responseDto =
                new CurrentAccountCashFlowRatioResponseDto("curAccId123", 100);

        when(gatewayCurrentAccountClient.getDataForCashFlowRatio(clientId))
                .thenReturn(ResponseEntity.ok(responseDto));
        when(accountHistoryRepository.findAccountHistoryWithDateByCurAccId("curAccId123"))
                .thenReturn(Optional.of(new AccountHistoryWithDateDto(accountHistory, accountDate)));

        cashFlowRatioService.getCashFlowRatio(clientId);

        assertEquals(100, accountDate.getCountDayReceipt());
        assertEquals(new BigDecimal("0.27"), accountHistory.getCashFlowRatio()); // 100 / 365 ≈ 0.27
    }

    @Test
    void getCashFlowRatio_success_caseLess365Days() {
        accountHistory.setOpeningDate(LocalDateTime.now().minusDays(100)); // < 365 дней
        CurrentAccountCashFlowRatioResponseDto responseDto =
                new CurrentAccountCashFlowRatioResponseDto("curAccId123", 50);

        when(gatewayCurrentAccountClient.getDataForCashFlowRatio(clientId))
                .thenReturn(ResponseEntity.ok(responseDto));
        when(accountHistoryRepository.findAccountHistoryWithDateByCurAccId("curAccId123"))
                .thenReturn(Optional.of(new AccountHistoryWithDateDto(accountHistory, accountDate)));

        cashFlowRatioService.getCashFlowRatio(clientId);

        assertEquals(50, accountDate.getCountDayReceipt());
        // 50 / 100 = 0.50
        assertEquals(new BigDecimal("0.50"), accountHistory.getCashFlowRatio());
    }

    @Test
    void getCashFlowRatio_nullResponse_throwsException() {
        when(gatewayCurrentAccountClient.getDataForCashFlowRatio(clientId)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class,
                () -> cashFlowRatioService.getCashFlowRatio(clientId));
    }

    @Test
    void getCashFlowRatio_non2xxStatus_throwsException() {
        CurrentAccountCashFlowRatioResponseDto responseDto =
                new CurrentAccountCashFlowRatioResponseDto("curAccId123", 100);

        when(gatewayCurrentAccountClient.getDataForCashFlowRatio(clientId))
                .thenReturn(new ResponseEntity<>(responseDto, HttpStatus.BAD_REQUEST));

        assertThrows(ResourceNotFoundException.class,
                () -> cashFlowRatioService.getCashFlowRatio(clientId));
    }

    @Test
    void getCashFlowRatio_nullBody_throwsException() {
        when(gatewayCurrentAccountClient.getDataForCashFlowRatio(clientId))
                .thenReturn(ResponseEntity.ok(null));

        assertThrows(ResourceNotFoundException.class,
                () -> cashFlowRatioService.getCashFlowRatio(clientId));
    }

    @Test
    void getCashFlowRatio_notFoundInRepository_throwsException() {
        CurrentAccountCashFlowRatioResponseDto responseDto =
                new CurrentAccountCashFlowRatioResponseDto("curAccId123", 100);

        when(gatewayCurrentAccountClient.getDataForCashFlowRatio(clientId))
                .thenReturn(ResponseEntity.ok(responseDto));
        when(accountHistoryRepository.findAccountHistoryWithDateByCurAccId("curAccId123"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> cashFlowRatioService.getCashFlowRatio(clientId));
    }

}
