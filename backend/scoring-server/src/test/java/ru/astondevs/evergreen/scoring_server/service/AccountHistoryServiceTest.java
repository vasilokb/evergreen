package ru.astondevs.evergreen.scoring_server.service;

import jakarta.persistence.Tuple;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.astondevs.evergreen.scoring_server.data.model.AccountHistory;
import ru.astondevs.evergreen.scoring_server.data.model.Score;
import ru.astondevs.evergreen.scoring_server.data.repository.ScoreRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.AccountHistoryResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.AccountHistoryMapper;
import ru.astondevs.evergreen.scoring_server.service.impl.AccountHistoryServiceImpl;
import ru.astondevs.evergreen.scoring_server.util.AccountHistoryCalculator;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountHistoryServiceTest {

    @Mock
    private ScoreRepository scoreRepository;

    @Mock
    private AccountHistoryMapper accountHistoryMapper;

    @InjectMocks
    private AccountHistoryServiceImpl accountHistoryService;

    @Test
    void getAccountHistory_shouldUpdateDataAndReturnResponseDto_whenDataExists() {
        UUID clientId = UUID.randomUUID();

        Score score = new Score();
        score.setId(UUID.randomUUID());

        AccountHistory ah1 = new AccountHistory();
        ah1.setBalanceAverage(BigDecimal.TEN);
        ah1.setCashFlowRatio(BigDecimal.ONE);
        ah1.setTurnoverAverage(BigDecimal.valueOf(2));

        AccountHistory ah2 = new AccountHistory();
        ah2.setBalanceAverage(BigDecimal.ONE);
        ah2.setCashFlowRatio(BigDecimal.ONE);
        ah2.setTurnoverAverage(BigDecimal.ONE);

        Tuple tuple1 = mock(Tuple.class);
        when(tuple1.get("Score", Score.class)).thenReturn(score);
        when(tuple1.get("AccountHistory", AccountHistory.class)).thenReturn(ah1);

        Tuple tuple2 = mock(Tuple.class);
        when(tuple2.get("AccountHistory", AccountHistory.class)).thenReturn(ah2);

        List<Tuple> queryResult = List.of(tuple1, tuple2);
        when(scoreRepository.findScoreWithAccountHistories(clientId)).thenReturn(queryResult);

        BigDecimal expectedCalc = AccountHistoryCalculator.calculate(List.of(ah1, ah2));

        AccountHistoryResponseDto expectedDto = mock(AccountHistoryResponseDto.class);
        when(accountHistoryMapper.toAccountHistoryResponseDto(eq(clientId), any(BigDecimal.class)))
                .thenReturn(expectedDto);

        AccountHistoryResponseDto result = accountHistoryService.getAccountHistory(clientId);

        assertThat(result).isSameAs(expectedDto);
        assertThat(score.getAccountHistory()).isEqualByComparingTo(expectedCalc);

        ArgumentCaptor<BigDecimal> captor = ArgumentCaptor.forClass(BigDecimal.class);
        verify(accountHistoryMapper).toAccountHistoryResponseDto(eq(clientId), captor.capture());
        assertThat(captor.getValue()).isEqualByComparingTo(expectedCalc);

        verify(scoreRepository).findScoreWithAccountHistories(clientId);
    }

    @Test
    void getAccountHistory_shouldThrowException_whenNoScore() {
        UUID clientId = UUID.randomUUID();
        when(scoreRepository.findScoreWithAccountHistories(clientId)).thenReturn(List.of());

        assertThatThrownBy(() -> accountHistoryService.getAccountHistory(clientId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Score");
    }

    @Test
    void getAccountHistory_shouldThrowException_whenNoAccountHistory() {
        UUID clientId = UUID.randomUUID();
        Score score = new Score();

        Tuple tuple = mock(Tuple.class);
        when(tuple.get("Score", Score.class)).thenReturn(score);

        List<Tuple> queryResult = Collections.singletonList(tuple);
        when(scoreRepository.findScoreWithAccountHistories(clientId)).thenReturn(queryResult);

        assertThatThrownBy(() -> accountHistoryService.getAccountHistory(clientId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("AccountHistory");
    }

}
