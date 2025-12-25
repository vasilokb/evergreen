package ru.astondevs.evergreen.scoring_server.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import ru.astondevs.evergreen.scoring_server.controller.impl.FinancialReportControllerImpl;
import ru.astondevs.evergreen.scoring_server.dto.request.ProfitabilityRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.request.TurnoverRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.ProfitabilityResponseDto;
import ru.astondevs.evergreen.scoring_server.dto.response.TurnoverResponseDto;
import ru.astondevs.evergreen.scoring_server.service.FinancialReportService;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinancialReportControllerTest {

    @Mock
    private FinancialReportService financialReportsService;

    @InjectMocks
    private FinancialReportControllerImpl financialReportController;

    private final UUID clientId = UUID.randomUUID();

    @Test
    void calculateProfitability_ShouldReturnDto_WhenServiceReturnsDto() {
        var requestDto = new ProfitabilityRequestDto(clientId, "123", "456");
        var expectedResponse = new ProfitabilityResponseDto("12");

        when(financialReportsService.calculateProfitability(requestDto)).thenReturn(expectedResponse);

        var response = financialReportController.calculateProfitability(requestDto);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());

        verify(financialReportsService).calculateProfitability(requestDto);
        verifyNoMoreInteractions(financialReportsService);
    }

    @Test
    void calculateTurnover_ShouldReturnDto_WhenServiceReturnsDto() {
        var requestDto = new TurnoverRequestDto(clientId, BigDecimal.TEN, BigDecimal.TEN);
        var expectedResponse = new TurnoverResponseDto("550e8400-e29b-41d4-a716-446655440000", "12");

        when(financialReportsService.calculateTurnover(requestDto)).thenReturn(expectedResponse);

        var response = financialReportController.calculateTurnover(requestDto);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());

        verify(financialReportsService).calculateTurnover(requestDto);
        verifyNoMoreInteractions(financialReportsService);
    }

}
