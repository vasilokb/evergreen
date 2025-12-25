package ru.astondevs.evergreen.scoring_server.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.astondevs.evergreen.scoring_server.controller.feign.GatewayBkiClient;
import ru.astondevs.evergreen.scoring_server.data.model.CreditHistory;
import ru.astondevs.evergreen.scoring_server.data.repository.CreditHistoryRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryBKIResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.service.OverdueDebtUpdateService;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class OverdueDebtUpdateServiceImpl implements OverdueDebtUpdateService {

    private final CreditHistoryRepository creditHistoryRepository;
    private final GatewayBkiClient gatewayBkiClient;

    @Override
    public void updateOverdueDebtForClient(String inn) {
        CreditHistoryBKIResponseDto creditHistoryBKIResponseDto = gatewayBkiClient.getCreditHistoryInn(inn).getBody();
        CreditHistory creditHistory = creditHistoryRepository.findByClientInn(inn).
                orElseThrow(() -> new ResourceNotFoundException("Кредитная история не найдена"));
        creditHistory.setOverdueDebt(calculateOverdueDebt(BigDecimal.valueOf(creditHistoryBKIResponseDto.overdue()),
                BigDecimal.valueOf(creditHistoryBKIResponseDto.amount())));
        creditHistoryRepository.save(creditHistory);
    }

    private BigDecimal calculateOverdueDebt(BigDecimal overdue, BigDecimal amount) {
        return overdue.divide(amount, 2, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
    }

}
