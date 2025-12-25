package ru.astondevs.evergreen.scoring_server.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.astondevs.evergreen.scoring_server.controller.feign.GatewayCurrentAccountClient;
import ru.astondevs.evergreen.scoring_server.data.model.AccountDate;
import ru.astondevs.evergreen.scoring_server.data.model.AccountHistory;
import ru.astondevs.evergreen.scoring_server.data.repository.AccountHistoryRepository;
import ru.astondevs.evergreen.scoring_server.dto.AccountHistoryWithDateDto;
import ru.astondevs.evergreen.scoring_server.dto.response.CurrentAccountCashFlowRatioResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.service.CashFlowRatioService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CashFlowRatioServiceImpl implements CashFlowRatioService {

    private final GatewayCurrentAccountClient gatewayCurrentAccountClient;

    private final AccountHistoryRepository accountHistoryRepository;

    private static final BigDecimal DAYS_IN_YEAR = new BigDecimal("365");

    @Override
    @Transactional
    public void getCashFlowRatio(UUID clientId) {

        ResponseEntity<CurrentAccountCashFlowRatioResponseDto> response =
                gatewayCurrentAccountClient.getDataForCashFlowRatio(clientId);
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new ResourceNotFoundException("Не удалось получить данные от CurrentAccount или тело ответа пусто");
        }
        CurrentAccountCashFlowRatioResponseDto responseDto = response.getBody();

        AccountHistoryWithDateDto accountHistoryWithDateDto =
                accountHistoryRepository.findAccountHistoryWithDateByCurAccId(responseDto.curAccId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Не найдены AccountHistory или AccountDate для curAccId =  " + responseDto.curAccId()));
        AccountHistory accountHistory = accountHistoryWithDateDto.accountHistory();
        AccountDate accountDate = accountHistoryWithDateDto.accountDate();

        accountDate.setCountDayReceipt(responseDto.dayReceipts());
        accountHistory.setCashFlowRatio(calculateCashFlowRatio(responseDto.dayReceipts(), accountHistory.getOpeningDate()));
    }

    private BigDecimal calculateCashFlowRatio(Integer dayReceipts, LocalDateTime openingDate) {
        return is365DaysOrMoreFromNow(openingDate) ?
                BigDecimal.valueOf(dayReceipts).divide(DAYS_IN_YEAR, 2, RoundingMode.HALF_UP) :
                BigDecimal.valueOf(dayReceipts).divide(
                        BigDecimal.valueOf(Math.abs(ChronoUnit.DAYS.between(LocalDateTime.now(), openingDate))),
                        2, RoundingMode.HALF_UP);
    }

    private boolean is365DaysOrMoreFromNow(LocalDateTime openingDate) {
        long daysDifference = Math.abs(ChronoUnit.DAYS.between(LocalDateTime.now(), openingDate));
        return daysDifference >= 365;
    }

}
