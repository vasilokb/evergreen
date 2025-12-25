package ru.astondevs.evergreen.scoring_server.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.astondevs.evergreen.scoring_server.data.model.Score;
import ru.astondevs.evergreen.scoring_server.data.repository.ScoreRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.PreliminaryDecisionNotificationResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.PreliminaryDecisionNotificationMapper;
import ru.astondevs.evergreen.scoring_server.service.impl.PreliminaryDecisionNotificationServiceImpl;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreliminaryDecisionNotificationServiceTest {

    @Mock
    private ScoreRepository scoreRepository;

    @Mock
    private PreliminaryDecisionNotificationMapper mapper;

    @InjectMocks
    private PreliminaryDecisionNotificationServiceImpl service;

    private UUID clientId;
    private UUID scoreId;

    @BeforeEach
    void setUp() {
        clientId = UUID.randomUUID();
        scoreId = UUID.randomUUID();
    }

    @Test
    void getPreliminaryDecisionNotification_success() {
        Score score = Score.builder()
                .id(scoreId)
                .scorePoint(750)
                .scoreDate(LocalDateTime.now())
                .build();

        PreliminaryDecisionNotificationResponseDto expectedDto =
                new PreliminaryDecisionNotificationResponseDto(scoreId, 750);

        when(scoreRepository.findByClientId(clientId)).thenReturn(Optional.of(score));
        when(mapper.toPreliminaryDecisionNotificationResponseDto(scoreId, 750))
                .thenReturn(expectedDto);

        PreliminaryDecisionNotificationResponseDto result =
                service.getPreliminaryDecisionNotification(clientId);

        assertNotNull(result);
        assertEquals(scoreId, result.scoreId());
        assertEquals(750, result.scorePoint());

        verify(scoreRepository).findByClientId(clientId);
        verify(mapper).toPreliminaryDecisionNotificationResponseDto(scoreId, 750);
    }

    @Test
    void getPreliminaryDecisionNotification_notFound() {
        when(scoreRepository.findByClientId(clientId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.getPreliminaryDecisionNotification(clientId));

        verify(scoreRepository).findByClientId(clientId);
        verifyNoInteractions(mapper);
    }

}
