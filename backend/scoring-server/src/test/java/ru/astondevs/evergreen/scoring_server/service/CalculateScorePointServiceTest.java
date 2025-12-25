package ru.astondevs.evergreen.scoring_server.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.astondevs.evergreen.scoring_server.data.model.Score;
import ru.astondevs.evergreen.scoring_server.data.repository.ScoreRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.CalculateScorePointResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.CalculateScorePointMapper;
import ru.astondevs.evergreen.scoring_server.service.impl.CalculateScorePointServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class CalculateScorePointServiceTest {

    @Mock
    private ScoreRepository scoreRepository;

    @Mock
    private CalculateScorePointMapper calculateScorePointMapper;

    @InjectMocks
    private CalculateScorePointServiceImpl calculateScorePointService;

    private final UUID clientId = UUID.randomUUID();
    private final LocalDateTime date = LocalDateTime.now();

    private Score createTestScore(BigDecimal accountHistory, BigDecimal creditHistory,
                                  BigDecimal financialReport, BigDecimal cbHistory) {
        Score score = new Score();
        score.setId(clientId);
        score.setAccountHistory(accountHistory);
        score.setCreditHistory(creditHistory);
        score.setFinancialReport(financialReport);
        score.setCbHistory(cbHistory);
        return score;
    }

    @Test
    void calculateScorePoint_ShouldReturnDto_WhenCbHistoryNotZero() {
        var score = createTestScore(
                BigDecimal.valueOf(80),
                BigDecimal.valueOf(70),
                BigDecimal.valueOf(90),
                BigDecimal.valueOf(50)
        );
        var expectedDto = new CalculateScorePointResponseDto(clientId, date, 58, "qwe");

        when(scoreRepository.findByClientId(clientId)).thenReturn(Optional.of(score));
        when(scoreRepository.save(score)).thenReturn(score);
        when(calculateScorePointMapper.toCalculateScorePointResponseDto(score)).thenReturn(expectedDto);

        var result = calculateScorePointService.calculateScorePoint(clientId);

        assertNotNull(result);
        assertEquals(expectedDto, result);

        verify(scoreRepository).findByClientId(clientId);
        verify(scoreRepository).save(score);
        verify(calculateScorePointMapper).toCalculateScorePointResponseDto(score);
        verify(calculateScorePointMapper, never()).toAnotherCalculateScorePointResponseDto(any());
    }

    @Test
    void calculateScorePoint_ShouldReturnDto_WhenCbHistoryZero() {
        var score = createTestScore(
                BigDecimal.valueOf(80),
                BigDecimal.valueOf(70),
                BigDecimal.valueOf(90),
                BigDecimal.ZERO
        );
        var expectedDto = new CalculateScorePointResponseDto(clientId, date, 55, "qwe");

        when(scoreRepository.findByClientId(clientId)).thenReturn(Optional.of(score));
        when(scoreRepository.save(score)).thenReturn(score);
        when(calculateScorePointMapper.toAnotherCalculateScorePointResponseDto(score)).thenReturn(expectedDto);

        var result = calculateScorePointService.calculateScorePoint(clientId);

        assertNotNull(result);
        assertEquals(expectedDto, result);

        verify(scoreRepository).findByClientId(clientId);
        verify(scoreRepository).save(score);
        verify(calculateScorePointMapper).toAnotherCalculateScorePointResponseDto(score);
        verify(calculateScorePointMapper, never()).toCalculateScorePointResponseDto(any());
    }

    @Test
    void calculateScorePoint_ShouldThrowException_WhenDataNotFound() {
        when(scoreRepository.findByClientId(clientId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> calculateScorePointService.calculateScorePoint(clientId));

        assertEquals("Данные не найдены", exception.getMessage());

        verify(scoreRepository).findByClientId(clientId);
        verify(scoreRepository, never()).save(any());
        verify(calculateScorePointMapper, never()).toCalculateScorePointResponseDto(any());
        verify(calculateScorePointMapper, never()).toAnotherCalculateScorePointResponseDto(any());
    }

}
