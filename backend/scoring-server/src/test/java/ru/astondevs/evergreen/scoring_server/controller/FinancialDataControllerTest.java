package ru.astondevs.evergreen.scoring_server.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import ru.astondevs.evergreen.scoring_server.controller.impl.FinancialDataControllerImpl;
import ru.astondevs.evergreen.scoring_server.dto.request.FinancialDataRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.FinancialDataResponseDto;
import ru.astondevs.evergreen.scoring_server.service.FinancialDataService;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinancialDataControllerTest {

    @Mock
    private FinancialDataService financialDataService;

    @InjectMocks
    private FinancialDataControllerImpl financialDataController;

    private final UUID clientId = UUID.randomUUID();

    @Test
    void getFinancialData_ShouldReturnDto_WhenServiceReturnsDto() {
        var requestDto = new FinancialDataRequestDto(clientId, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN);
        var expectedResponse = new FinancialDataResponseDto(clientId, BigDecimal.TEN, "success", "qwerty");

        when(financialDataService.getFinancialData(requestDto)).thenReturn(expectedResponse);

        var response = financialDataController.getFinancialData(requestDto);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());

        verify(financialDataService).getFinancialData(requestDto);
        verifyNoMoreInteractions(financialDataService);
    }

}
