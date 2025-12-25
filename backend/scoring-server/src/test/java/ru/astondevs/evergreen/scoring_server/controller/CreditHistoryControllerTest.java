package ru.astondevs.evergreen.scoring_server.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import ru.astondevs.evergreen.scoring_server.controller.impl.CreditHistoryControllerImpl;
import ru.astondevs.evergreen.scoring_server.dto.request.CreditHistoryRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryResponseDto;
import ru.astondevs.evergreen.scoring_server.service.CreditHistoryService;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreditHistoryControllerTest {

    @Mock
    private CreditHistoryService creditHistoryService;

    @InjectMocks
    private CreditHistoryControllerImpl creditHistoryController;

    private final UUID clientId = UUID.randomUUID();

    @Test
    void getCreditHistory_ShouldReturnDto_WhenServiceReturnsDto() {
        var requestDto = new CreditHistoryRequestDto("q", "w", "e", "r", "t", "y");
        var expectedResponse = new CreditHistoryResponseDto(clientId, clientId, BigDecimal.TEN, "qwerty");

        when(creditHistoryService.getCreditHistory(requestDto)).thenReturn(expectedResponse);

        var response = creditHistoryController.getCreditHistory(requestDto);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());

        verify(creditHistoryService).getCreditHistory(requestDto);
        verifyNoMoreInteractions(creditHistoryService);
    }

}
