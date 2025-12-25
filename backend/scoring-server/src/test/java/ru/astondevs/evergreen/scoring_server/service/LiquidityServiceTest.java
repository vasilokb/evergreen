package ru.astondevs.evergreen.scoring_server.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReportDate;
import ru.astondevs.evergreen.scoring_server.data.repository.FinancialReportRepository;
import ru.astondevs.evergreen.scoring_server.dto.LiquidityBundleDto;
import ru.astondevs.evergreen.scoring_server.dto.request.LiquidityRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.LiquidityResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.LiquidityMapper;
import ru.astondevs.evergreen.scoring_server.service.impl.LiquidityServiceImpl;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LiquidityServiceTest {

    @Mock
    private FinancialReportRepository financialReportRepository;

    @Mock
    private LiquidityMapper liquidityMapper;

    @InjectMocks
    private LiquidityServiceImpl liquidityService;

    private UUID clientId;
    private FinancialReport financialReport;
    private FinancialReportDate financialReportDate;

    @BeforeEach
    void setUp() {
        clientId = UUID.randomUUID();
        financialReport = new FinancialReport();
        financialReportDate = new FinancialReportDate();
    }

    @Test
    void getLiquidity_shouldReturnResponse_whenClientExists() {
        // given
        LiquidityRequestDto request = LiquidityRequestDto.builder()
                .clientId(clientId)
                .currentAssets(new BigDecimal("100"))
                .currentLiabilities(new BigDecimal("50"))
                .build();

        LiquidityBundleDto bundle = new LiquidityBundleDto(financialReport, financialReportDate);

        when(financialReportRepository.findFullDataForLiquidityByClientId(clientId))
                .thenReturn(Optional.of(bundle));

        BigDecimal expectedLiquidity = new BigDecimal("2.00");
        LiquidityResponseDto expectedResponse = LiquidityResponseDto.builder()
                .clientId(clientId.toString())
                .liquidity(expectedLiquidity)
                .build();

        when(liquidityMapper.toLiquidityResponseDto(eq(clientId), eq(expectedLiquidity)))
                .thenReturn(expectedResponse);

        // when
        LiquidityResponseDto actual = liquidityService.getLiquidity(request);

        // then
        assertThat(actual).isEqualTo(expectedResponse);
        assertThat(financialReport.getLiquidity()).isEqualByComparingTo(expectedLiquidity);
        assertThat(financialReportDate.getCurrentAssets()).isEqualByComparingTo(request.currentAssets());
        assertThat(financialReportDate.getCurrentLiabilities()).isEqualByComparingTo(request.currentLiabilities());

        verify(financialReportRepository).findFullDataForLiquidityByClientId(clientId);
        verify(liquidityMapper).toLiquidityResponseDto(clientId, expectedLiquidity);
    }

    @Test
    void getLiquidity_shouldThrowException_whenClientNotFound() {
        // given
        LiquidityRequestDto request = LiquidityRequestDto.builder()
                .clientId(clientId)
                .currentAssets(BigDecimal.ONE)
                .currentLiabilities(BigDecimal.ONE)
                .build();

        when(financialReportRepository.findFullDataForLiquidityByClientId(clientId))
                .thenReturn(Optional.empty());

        // expect
        assertThatThrownBy(() -> liquidityService.getLiquidity(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("clientId = " + clientId);

        verify(financialReportRepository).findFullDataForLiquidityByClientId(clientId);
        verifyNoInteractions(liquidityMapper);
    }

    @Test
    void calculateLiquidity_shouldDivideAndRoundCorrectly() {
        // given
        BigDecimal currentAssets = new BigDecimal("10");
        BigDecimal currentLiabilities = new BigDecimal("3");

        // when
        BigDecimal result = invokeCalculateLiquidity(currentAssets, currentLiabilities);

        // then
        assertThat(result).isEqualByComparingTo(new BigDecimal("3.33"));
    }

    // helper to call private method via reflection
    private BigDecimal invokeCalculateLiquidity(BigDecimal currentAssets, BigDecimal currentLiabilities) {
        try {
            var method = LiquidityServiceImpl.class.getDeclaredMethod("calculateLiquidity", BigDecimal.class, BigDecimal.class);
            method.setAccessible(true);
            return (BigDecimal) method.invoke(liquidityService, currentAssets, currentLiabilities);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
