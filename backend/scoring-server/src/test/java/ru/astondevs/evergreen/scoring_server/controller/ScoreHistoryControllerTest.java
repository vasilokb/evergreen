package ru.astondevs.evergreen.scoring_server.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import ru.astondevs.evergreen.scoring_server.controller.impl.ScoreHistoryControllerImpl;
import ru.astondevs.evergreen.scoring_server.dto.response.ScoreHistoryResponseDto;
import ru.astondevs.evergreen.scoring_server.service.ScoreHistoryService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScoreHistoryControllerTest {

    @Mock
    private ScoreHistoryService scoreHistoryService;

    @InjectMocks
    private ScoreHistoryControllerImpl scoreHistoryController;

    private final UUID clientId = UUID.randomUUID();

    @Test
    void getScoreHistory_ShouldReturnList_WhenServiceReturnsDto() {
        var expectedList = List.of(
                new ScoreHistoryResponseDto(LocalDate.now(), 7),
                new ScoreHistoryResponseDto(LocalDate.now().minusDays(1), 6),
                new ScoreHistoryResponseDto(LocalDate.now().minusDays(2), 5)
        );

        when(scoreHistoryService.getScoreHistory(clientId)).thenReturn(expectedList);

        var response = scoreHistoryController.getScoreHistory(clientId);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedList, response.getBody());

        verify(scoreHistoryService).getScoreHistory(clientId);
        verifyNoMoreInteractions(scoreHistoryService);
    }

}
