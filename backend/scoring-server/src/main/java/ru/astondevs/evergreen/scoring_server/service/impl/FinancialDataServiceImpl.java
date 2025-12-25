package ru.astondevs.evergreen.scoring_server.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReportDate;
import ru.astondevs.evergreen.scoring_server.data.model.Score;
import ru.astondevs.evergreen.scoring_server.data.repository.FinancialReportRepository;
import ru.astondevs.evergreen.scoring_server.dto.FinancialDataBundleDto;
import ru.astondevs.evergreen.scoring_server.dto.request.FinancialDataRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.FinancialDataResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.FinancialDataMapper;
import ru.astondevs.evergreen.scoring_server.service.FinancialDataService;
import ru.astondevs.evergreen.scoring_server.util.FinancialDataCalculator;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class FinancialDataServiceImpl implements FinancialDataService {

    private final FinancialReportRepository financialReportRepository;

    private final FinancialDataCalculator financialDataCalculator;

    private final FinancialDataMapper financialDataMapper;

    @Override
    @Transactional
    public FinancialDataResponseDto getFinancialData(FinancialDataRequestDto financialDataRequestDto) {

        FinancialDataBundleDto bundle = financialReportRepository.findFullDataForFinancialDataByClientId(financialDataRequestDto.clientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data for financial data not found for clientId = " + financialDataRequestDto.clientId()));

        FinancialReport financialReport = bundle.financialReport();
        FinancialReportDate financialReportDate = bundle.financialReportDate();
        Score score = bundle.score();

        BigDecimal financialData = financialDataCalculator.calculate(financialReport, financialDataRequestDto);

        financialReportDate.setRevenue(financialDataRequestDto.revenue());
        financialReportDate.setProfit(financialDataRequestDto.profit());
        financialReportDate.setProfitBeforeTax(financialDataRequestDto.profit_before_tax());

        score.setFinancialReport(financialData);

        return financialDataMapper.toFinancialDataResponseDto(financialDataRequestDto, financialData);
    }

}
