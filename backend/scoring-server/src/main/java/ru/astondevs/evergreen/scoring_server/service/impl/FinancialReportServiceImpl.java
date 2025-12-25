package ru.astondevs.evergreen.scoring_server.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.astondevs.evergreen.scoring_server.data.model.Client;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.data.repository.ClientRepository;
import ru.astondevs.evergreen.scoring_server.data.repository.FinancialReportRepository;
import ru.astondevs.evergreen.scoring_server.dto.request.ProfitabilityRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.request.TurnoverRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.ProfitabilityResponseDto;
import ru.astondevs.evergreen.scoring_server.dto.response.TurnoverResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.FinancialReportMapper;
import ru.astondevs.evergreen.scoring_server.service.FinancialReportService;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class FinancialReportServiceImpl implements FinancialReportService {

    private final FinancialReportRepository financialReportRepository;
    private final ClientRepository clientRepository;
    private final FinancialReportMapper financialReportMapper;

    @Override
    @Transactional
    public ProfitabilityResponseDto calculateProfitability(ProfitabilityRequestDto profitabilityRequestDTO) {
        Client client = clientRepository.findById(profitabilityRequestDTO.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Клиент с таким ID не найден"));

        BigDecimal profitability = calculateProfitability(
                profitabilityRequestDTO.profit(),
                profitabilityRequestDTO.averageValue()
        );

        return financialReportRepository
                .findByClientId(profitabilityRequestDTO.clientId())
                .map(financialReport -> {
                    financialReport.setProfitability(profitability);
                    return financialReport;
                })
                .map(financialReportRepository::save)
                .map(financialReportMapper::toProfitabilityResponseDto)
                .orElseGet(() -> financialReportMapper.toProfitabilityResponseDto(
                        financialReportRepository.save(createFinancialReport(
                                client,
                                profitability,
                                BigDecimal.ZERO,
                                BigDecimal.ZERO,
                                BigDecimal.ZERO
                        ))
                ));
    }

    @Override
    @Transactional
    public TurnoverResponseDto calculateTurnover(TurnoverRequestDto turnoverRequestDto) {
        Client client = clientRepository.findById(turnoverRequestDto.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Клиент с таким ID не найден"));

        BigDecimal turnover = calculateTurnover(
                turnoverRequestDto.revenue(),
                turnoverRequestDto.averageValue()
        );

        return financialReportRepository
                .findByClientId(turnoverRequestDto.clientId())
                .map(financialReport -> {
                    financialReport.setTurnover(turnover);
                    return financialReport;
                })
                .map(financialReportRepository::save)
                .map(financialReportMapper::toTurnoverResponseDto)
                .orElseGet(() -> financialReportMapper.toTurnoverResponseDto(
                        financialReportRepository.save(createFinancialReport(
                                client,
                                BigDecimal.ZERO,
                                BigDecimal.ZERO,
                                BigDecimal.ZERO,
                                turnover
                        ))
                ));
    }

    private BigDecimal calculateTurnover(BigDecimal revenue, BigDecimal averageValue) {
        return revenue.divide(averageValue, 4, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateProfitability(String profit, String averageValue) {
        BigDecimal decProfit = new BigDecimal(profit);
        BigDecimal decAverageValue = new BigDecimal(averageValue);
        return decProfit.divide(decAverageValue, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }

    private FinancialReport createFinancialReport(Client client, BigDecimal profitability, BigDecimal liquidity, BigDecimal autonomy, BigDecimal turnover) {
        return FinancialReport.builder()
                .client(client)
                .liquidity(liquidity)
                .autonomy(autonomy)
                .profitability(profitability)
                .turnover(turnover)
                .build();
    }

}
