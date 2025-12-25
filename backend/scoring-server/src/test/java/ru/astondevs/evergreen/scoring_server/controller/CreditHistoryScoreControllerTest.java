package ru.astondevs.evergreen.scoring_server.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import ru.astondevs.evergreen.scoring_server.controller.impl.CreditHistoryScoreControllerImpl;
import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryScoreResponseDto;
import ru.astondevs.evergreen.scoring_server.service.CreditHistoryScoreService;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreditHistoryScoreControllerTest {

    @Mock
    private CreditHistoryScoreService creditHistoryScoreService;

    @InjectMocks
    private CreditHistoryScoreControllerImpl creditHistoryScoreController;

    private final UUID clientId = UUID.randomUUID();

    @Test
    void calculateCreditHistoryScore_ShouldReturnDto_WhenServiceReturnsDto() {
        var expectedDto = new CreditHistoryScoreResponseDto(clientId, BigDecimal.TEN, "success", "qwerty");

        when(creditHistoryScoreService.calculateCreditHistoryScore(clientId)).thenReturn(expectedDto);

        var response = creditHistoryScoreController.calculateCreditHistoryScore(clientId);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedDto, response.getBody());

        verify(creditHistoryScoreService).calculateCreditHistoryScore(clientId);
        verifyNoMoreInteractions(creditHistoryScoreService);
    }

}
