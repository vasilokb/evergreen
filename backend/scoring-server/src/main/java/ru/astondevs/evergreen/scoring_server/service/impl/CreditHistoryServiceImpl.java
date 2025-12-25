package ru.astondevs.evergreen.scoring_server.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import ru.astondevs.evergreen.scoring_server.controller.feign.GatewayBkiClient;
import ru.astondevs.evergreen.scoring_server.data.model.CBHistory;
import ru.astondevs.evergreen.scoring_server.data.model.Client;
import ru.astondevs.evergreen.scoring_server.data.model.CreditHistory;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.data.repository.CBHistoryRepository;
import ru.astondevs.evergreen.scoring_server.data.repository.ClientRepository;
import ru.astondevs.evergreen.scoring_server.data.repository.CreditHistoryRepository;
import ru.astondevs.evergreen.scoring_server.data.repository.FinancialReportRepository;
import ru.astondevs.evergreen.scoring_server.dto.request.CreditHistoryRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.BkiResponseDto;
import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.CBHistoryMapper;
import ru.astondevs.evergreen.scoring_server.mapper.CreditHistoryMapper;
import ru.astondevs.evergreen.scoring_server.service.CreditHistoryService;
import ru.astondevs.evergreen.scoring_server.util.CreditHistoryCalculator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class CreditHistoryServiceImpl implements CreditHistoryService {

    private final ClientRepository clientRepository;

    private final GatewayBkiClient gatewayBkiClient;

    private final CBHistoryRepository cbHistoryRepository;

    private final FinancialReportRepository financialReportRepository;

    private final CreditHistoryMapper creditHistoryMapper;

    private final CBHistoryMapper cbHistoryMapper;

    private final CreditHistoryRepository creditHistoryRepository;

    @Override
    @Transactional
    public CreditHistoryResponseDto getCreditHistory(CreditHistoryRequestDto creditHistoryRequestDto) {
        Client client = clientRepository.findClientByInnAndOgrn(creditHistoryRequestDto.inn(),
                creditHistoryRequestDto.ogrn()).orElseThrow(() ->
                new ResourceNotFoundException("Клиент с таким ID не " + "найден"));

        ResponseEntity<BkiResponseDto> response = gatewayBkiClient.getHistory(creditHistoryRequestDto);
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new ResourceNotFoundException("Не удалось получить данные от BKI или тело ответа пусто");
        }
        BkiResponseDto bkiResponseDto = response.getBody();

        FinancialReport financialReport = financialReportRepository.findByClientId(client.getId()).orElseThrow(() ->
                new ResourceNotFoundException("Финансовый отчет с таким ID не " + "найден"));
        BigDecimal profit = financialReport.getFinancialReportsDate().getProfit();

        Integer openLoans = CreditHistoryCalculator.calculateOpenLoans(bkiResponseDto);
        BigDecimal totalDebt = CreditHistoryCalculator.calculateTotalDebt(bkiResponseDto);
        Boolean overdue = CreditHistoryCalculator.calculateOverdue(bkiResponseDto);
        LocalDate averageLoanTerm = CreditHistoryCalculator.calculateAverageLoanTerm(bkiResponseDto);
        BigDecimal debtIncomeRatio = CreditHistoryCalculator.calculateDebtIncomeRatio(totalDebt, profit);


        CreditHistory creditHistory = CreditHistory.builder()
                .client(client)
                .totalLoans(CreditHistoryCalculator.calculateTotalClosedLoans(bkiResponseDto))
                .earlyRepayment(CreditHistoryCalculator.calculateEarlyRepayment(bkiResponseDto))
                .overdueDebt(CreditHistoryCalculator.calculateOverdueDebtRatio(bkiResponseDto))
                .creditHistoryDates(new ArrayList<>())
                .build();

        CreditHistory savedCreditHistory = creditHistoryRepository.save(creditHistory);


        CBHistory cbHistory = saveCBHistory(client, openLoans, totalDebt, overdue, averageLoanTerm, debtIncomeRatio);

        BigDecimal creditHistoryIndicator = CreditHistoryCalculator.calculateCreditHistoryIndicator(openLoans, totalDebt,
                overdue, averageLoanTerm, debtIncomeRatio);

        if (!openLoans.equals(0)) {
            return creditHistoryMapper.toCreditHistoryResponseDto(cbHistory, creditHistoryIndicator);
        }
        else {
            return creditHistoryMapper.toCreditHistoryResponseDto(cbHistory);
        }
    }

    private CBHistory saveCBHistory(Client client, Integer openLoans, BigDecimal totalDebt, Boolean overdue,
                                    LocalDate averageLoanTerm, BigDecimal debtIncomeRatio) {
        CBHistory cbHistory = cbHistoryMapper.toEntity(client, openLoans, totalDebt, overdue, averageLoanTerm, debtIncomeRatio);
        return cbHistoryRepository.save(cbHistory);
    }

}
