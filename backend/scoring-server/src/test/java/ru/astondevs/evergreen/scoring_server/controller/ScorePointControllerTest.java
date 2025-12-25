package ru.astondevs.evergreen.scoring_server.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import ru.astondevs.evergreen.scoring_server.controller.impl.ScorePointControllerImpl;
import ru.astondevs.evergreen.scoring_server.dto.response.ScorePointResponseDto;
import ru.astondevs.evergreen.scoring_server.service.ScorePointService;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScorePointControllerTest {

    @Mock
    private ScorePointService scorePointService;

    @InjectMocks
    private ScorePointControllerImpl scorePointController;

    private final UUID clientId = UUID.randomUUID();

    @Test
    void getScorePoint_ShouldReturnDto_WhenServiceReturnsDto() {
        var expectedDto = new ScorePointResponseDto(7);

        when(scorePointService.getScorePoint(clientId)).thenReturn(expectedDto);

        var response = scorePointController.getScorePoint(clientId);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedDto, response.getBody());

        verify(scorePointService).getScorePoint(clientId);
        verifyNoMoreInteractions(scorePointService);
    }

}
