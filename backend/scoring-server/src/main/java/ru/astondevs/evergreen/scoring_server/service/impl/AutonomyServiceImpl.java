package ru.astondevs.evergreen.scoring_server.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.data.repository.FinancialReportRepository;
import ru.astondevs.evergreen.scoring_server.dto.request.AutonomyRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.AutonomyResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.AutonomyMapper;
import ru.astondevs.evergreen.scoring_server.service.AutonomyService;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class AutonomyServiceImpl implements AutonomyService {

    private final FinancialReportRepository financialReportRepository;
    private final AutonomyMapper autonomyMapper;

    @Override
    public AutonomyResponseDto calculateAutonomyService(AutonomyRequestDto autonomyRequestDto) {
        FinancialReport financialReport = financialReportRepository.findByClientId(autonomyRequestDto.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Данные не найдены"));
        financialReport.setAutonomy(calculateAutonomy(autonomyRequestDto.equity(),
                autonomyRequestDto.balanceCurrency()));

        return autonomyMapper.toAutonomyResponseDto(financialReportRepository.save(financialReport));
    }

    private BigDecimal calculateAutonomy(BigDecimal equity, BigDecimal balanceCurrency) {
        return equity.divide(balanceCurrency, 2, RoundingMode.HALF_UP);
    }

}
