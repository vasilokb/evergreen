package ru.astondevs.evergreen.scoring_server.service.impl;

import jakarta.persistence.Tuple;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.astondevs.evergreen.scoring_server.controller.feign.GatewayLoanDealClient;
import ru.astondevs.evergreen.scoring_server.data.model.CreditHistory;
import ru.astondevs.evergreen.scoring_server.data.model.CreditHistoryDate;
import ru.astondevs.evergreen.scoring_server.data.repository.CreditHistoryRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.LoanDealEarlyRepaymentResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.service.EarlyRepaymentService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EarlyRepaymentServiceImpl implements EarlyRepaymentService {

    private final CreditHistoryRepository creditHistoryRepository;

    private final GatewayLoanDealClient gatewayLoanDealClient;

    @Override
    @Transactional
    public void getEarlyRepayment(UUID clientId) {

        ResponseEntity<LoanDealEarlyRepaymentResponseDto> response =
                gatewayLoanDealClient.getDataForEarlyRepayment(clientId);
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new ResourceNotFoundException("Не удалось получить данные от LoanDeal или тело ответа пусто");
        }
        LoanDealEarlyRepaymentResponseDto responseDto = response.getBody();

        List<Tuple> creditHistoryWithDates = creditHistoryRepository.findCreditHistoryWithDates(clientId);
        if (creditHistoryWithDates == null || creditHistoryWithDates.isEmpty()) {
            throw new ResourceNotFoundException("Не найден CreditHistory для клиента с clientId = " + clientId);
        }

        CreditHistory creditHistory = creditHistoryWithDates.get(0).get("creditHistory", CreditHistory.class);
        List<CreditHistoryDate> creditHistoryDates = creditHistoryWithDates.stream()
                .map(row -> row.get("creditHistoryDate", CreditHistoryDate.class))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (creditHistoryDates.isEmpty()) {
            throw new ResourceNotFoundException("Не найдены creditHistoryDate для клиента с clientId = " + clientId);
        }

        for (LoanDealEarlyRepaymentResponseDto.LoanData loan : responseDto.loanList()) {
            upsertCreditHistoryDate(creditHistory, creditHistoryDates, loan);
        }

        BigDecimal earlyRepayment = calculateEarlyRepayment(responseDto);
        creditHistory.setEarlyRepayment(earlyRepayment);
    }

    private void upsertCreditHistoryDate(CreditHistory creditHistory, List<CreditHistoryDate> creditHistoryDates,
                                         LoanDealEarlyRepaymentResponseDto.LoanData loan) {
        creditHistoryDates.stream()
                .filter(chd -> loan.creditNumber().equals(chd.getCreditNumber()))
                .findFirst()
                .ifPresentOrElse(
                        existing -> {
                            existing.setLoanTerm(loan.loanTerm());
                            existing.setRealLoanTerm(loan.realLoanTerm());
                        },
                        () -> creditHistoryDates.add(
                                CreditHistoryDate.builder()
                                        .creditHistory(creditHistory)
                                        .creditNumber(loan.creditNumber())
                                        .loanTerm(loan.loanTerm())
                                        .realLoanTerm(loan.realLoanTerm())
                                        .build()
                        )
                );
    }

    private BigDecimal calculateEarlyRepayment(LoanDealEarlyRepaymentResponseDto responseDto) {
        return responseDto.loanList().stream()
                .map(loan -> BigDecimal.valueOf(loan.loanTerm())
                        .divide(BigDecimal.valueOf(loan.realLoanTerm()), 2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
