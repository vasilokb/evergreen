package ru.astondevs.evergreen.scoring_server.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.astondevs.evergreen.scoring_server.data.model.Score;
import ru.astondevs.evergreen.scoring_server.data.repository.ScoreRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.ScorePointResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.ScorePointMapper;
import ru.astondevs.evergreen.scoring_server.service.impl.ScorePointServiceImpl;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScorePointServiceTest {

    @Mock
    private ScoreRepository scoreRepository;

    @Mock
    private ScorePointMapper scorePointMapper;

    @InjectMocks
    private ScorePointServiceImpl scorePointService;

    private final UUID clientId = UUID.randomUUID();

    @Test
    void getScorePoint_ShouldReturnDto_WhenClientAndScoreFound() {
        var score = mock(Score.class);
        var expectedDto = new ScorePointResponseDto(7);

        when(scoreRepository.findByClientId(clientId)).thenReturn(Optional.of(score));
        when(scorePointMapper.toScorePointResponseDto(score)).thenReturn(expectedDto);

        var result = scorePointService.getScorePoint(clientId);

        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(scoreRepository).findByClientId(clientId);
        verify(scorePointMapper).toScorePointResponseDto(score);
    }

    @Test
    void getScorePoint_ShouldThrowException_WhenClientNotFound() {
        when(scoreRepository.findByClientId(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                scorePointService.getScorePoint(UUID.randomUUID())
        );

        verify(scoreRepository).findByClientId(any(UUID.class));
    }

}
