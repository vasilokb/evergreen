package ru.astondevs.evergreen.scoring_server.service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.astondevs.evergreen.scoring_server.data.model.ScoreHistory;
import ru.astondevs.evergreen.scoring_server.data.model.ScoreHistoryId;
import ru.astondevs.evergreen.scoring_server.data.repository.ScoreHistoryRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.ScoreHistoryResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ScoreHistoryException;
import ru.astondevs.evergreen.scoring_server.mapper.ScoreHistoryMapper;
import ru.astondevs.evergreen.scoring_server.service.impl.ScoreHistoryServiceImpl;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScoreHistoryServiceTest {

    @Mock
    private ScoreHistoryRepository repository;

    @Mock
    private ScoreHistoryMapper mapper;

    @InjectMocks
    private ScoreHistoryServiceImpl service;

    @Test
    void getScoreHistory_shouldReturnList_whenDataExists() {
        UUID clientId = UUID.randomUUID();
        ScoreHistoryId id = new ScoreHistoryId(LocalDate.now(), clientId);
        ScoreHistory entity = ScoreHistory.builder().id(id).scorePoint(120).build();
        ScoreHistoryResponseDto dto = new ScoreHistoryResponseDto(id.getScoreDate(), 120);

        when(repository.findByClientId(clientId)).thenReturn(List.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        List<ScoreHistoryResponseDto> result = service.getScoreHistory(clientId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).scorePoint()).isEqualTo(120);

        verify(repository).findByClientId(clientId);
        verify(mapper).toDto(entity);
    }

    @Test
    void getScoreHistory_shouldThrowException_whenNoData() {
        UUID clientId = UUID.randomUUID();

        when(repository.findByClientId(clientId)).thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> service.getScoreHistory(clientId))
                .isInstanceOf(ScoreHistoryException.class)
                .hasMessage("Данные об изменении скор-рейтинга отсутствуют");
    }

}
