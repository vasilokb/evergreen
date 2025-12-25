package ru.astondevs.evergreen.scoring_server.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReportDate;
import ru.astondevs.evergreen.scoring_server.data.repository.FinancialReportRepository;
import ru.astondevs.evergreen.scoring_server.dto.LiquidityBundleDto;
import ru.astondevs.evergreen.scoring_server.dto.request.LiquidityRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.LiquidityResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.LiquidityMapper;
import ru.astondevs.evergreen.scoring_server.service.LiquidityService;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class LiquidityServiceImpl implements LiquidityService {

    private final FinancialReportRepository financialReportRepository;

    private final LiquidityMapper liquidityMapper;

    @Override
    @Transactional
    public LiquidityResponseDto getLiquidity(LiquidityRequestDto liquidityRequestDto) {

        LiquidityBundleDto bundle =
                financialReportRepository.findFullDataForLiquidityByClientId(liquidityRequestDto.clientId())
                        .orElseThrow(() -> new ResourceNotFoundException("Не найден клиент с clientId = "
                                + liquidityRequestDto.clientId()));

        FinancialReport financialReport = bundle.financialReport();
        FinancialReportDate financialReportDate = bundle.financialReportDate();

        BigDecimal liquidity = calculateLiquidity(liquidityRequestDto.currentAssets(),
                liquidityRequestDto.currentLiabilities());

        financialReportDate.setCurrentAssets(liquidityRequestDto.currentAssets());
        financialReportDate.setCurrentLiabilities(liquidityRequestDto.currentLiabilities());
        financialReport.setLiquidity(liquidity);

        return liquidityMapper.toLiquidityResponseDto(liquidityRequestDto.clientId(), liquidity);
    }

    private BigDecimal calculateLiquidity(BigDecimal currentAssets, BigDecimal currentLiabilities) {
        return currentAssets.divide(currentLiabilities, 2, RoundingMode.HALF_UP);
    }

}
