package ru.astondevs.evergreen.scoring_server.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import ru.astondevs.evergreen.scoring_server.controller.impl.CalculateScorePointControllerImpl;
import ru.astondevs.evergreen.scoring_server.dto.response.CalculateScorePointResponseDto;
import ru.astondevs.evergreen.scoring_server.service.CalculateScorePointService;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalculateScorePointControllerTest {

    @Mock
    private CalculateScorePointService calculateScorePointService;

    @InjectMocks
    private CalculateScorePointControllerImpl calculateScorePointController;

    private final UUID clientId = UUID.randomUUID();
    private final LocalDateTime date = LocalDateTime.now();

    @Test
    void calculateScorePoint_ShouldReturnDto_WhenServiceReturnsDto() {
        var expectedDto = new CalculateScorePointResponseDto(clientId, date, 58, "qwe");

        when(calculateScorePointService.calculateScorePoint(clientId)).thenReturn(expectedDto);

        var response = calculateScorePointController.calculateScorePoint(clientId);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedDto, response.getBody());

        verify(calculateScorePointService).calculateScorePoint(clientId);
        verifyNoMoreInteractions(calculateScorePointService);
    }

}
