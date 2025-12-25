package ru.astondevs.evergreen.scoring_server.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.astondevs.evergreen.scoring_server.controller.feign.GatewayCurrentAccountClient;
import ru.astondevs.evergreen.scoring_server.data.model.AccountHistory;
import ru.astondevs.evergreen.scoring_server.data.repository.AccountHistoryRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.AccountOperationsResponseDTO;
import ru.astondevs.evergreen.scoring_server.dto.response.AvgDailyTurnoverResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.service.AvgDailyTurnoverService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AvgDailyTurnoverServiceImpl implements AvgDailyTurnoverService {

    private final AccountHistoryRepository accountHistoryRepository;
    private final GatewayCurrentAccountClient gatewayCurrentAccountClient;
    private static final String STATUS_SUCCESS = "success";
    private static final String SUCCESS_MESSAGE = "Средний дневной оборот по счёту успешно рассчитан и сохранен в базе данных.";
    private static final String MS_CURRENT_ACCOUNT_ERROR = "Данные от MS CurrentAccount не получены";

    @Override
    @Transactional
    public AvgDailyTurnoverResponseDto calculateAvgDailyTurnover(UUID clientId) {

            ResponseEntity<AccountOperationsResponseDTO> response = gatewayCurrentAccountClient.getAccountOperations(clientId);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new ResourceNotFoundException(MS_CURRENT_ACCOUNT_ERROR);
            }

            AccountOperationsResponseDTO operations = response.getBody();


            String turnoverAverage = calculateTurnover(
                    operations.incomingAmount(),
                    operations.expenseAmount()
            );

            saveTurnoverResult(clientId,turnoverAverage);

            return new AvgDailyTurnoverResponseDto(
                    clientId,
                    turnoverAverage,
                    STATUS_SUCCESS,
                    SUCCESS_MESSAGE

            );
    }

    public String calculateTurnover(BigDecimal incomingAmount, BigDecimal expenseAmount) {
        BigDecimal totalOperations = incomingAmount.add(expenseAmount);
        BigDecimal dailyAverage = totalOperations.divide(new BigDecimal(365), 10, RoundingMode.HALF_UP);
        double logResult = Math.log(1 + dailyAverage.doubleValue());
        return String.format(Locale.US, "%.2f", logResult);
    }

    public void saveTurnoverResult(UUID clientId, String averageDailyTurnover) {
        AccountHistory history = accountHistoryRepository.findByClientId(clientId)
                .orElse(new AccountHistory());

        history.setId(clientId);

        history.setTurnoverAverage(new BigDecimal(averageDailyTurnover));

        accountHistoryRepository.save(history);
    }

}
