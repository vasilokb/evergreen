package ru.astondevs.evergreen.scoring_server.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import ru.astondevs.evergreen.scoring_server.controller.impl.AvgDailyTurnoverControllerImpl;
import ru.astondevs.evergreen.scoring_server.dto.response.AvgDailyTurnoverResponseDto;
import ru.astondevs.evergreen.scoring_server.service.AvgDailyTurnoverService;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AvgDailyTurnoverControllerTest {

    @Mock
    private AvgDailyTurnoverService avgDailyTurnoverService;

    @InjectMocks
    private AvgDailyTurnoverControllerImpl avgDailyTurnoverController;

    private final UUID clientId = UUID.randomUUID();

    @Test
    void getAverageDailyTurnover_ShouldReturnDto_WhenServiceReturnsDto() {
        var expectedDto = new AvgDailyTurnoverResponseDto(clientId, "180", "success", "qwerty");

        when(avgDailyTurnoverService.calculateAvgDailyTurnover(clientId)).thenReturn(expectedDto);

        var response = avgDailyTurnoverController.getAverageDailyTurnover(clientId);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedDto, response.getBody());

        verify(avgDailyTurnoverService).calculateAvgDailyTurnover(clientId);
        verifyNoMoreInteractions(avgDailyTurnoverService);
    }

}
