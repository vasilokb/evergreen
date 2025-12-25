package ru.astondevs.evergreen.scoring_server.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReportDate;
import ru.astondevs.evergreen.scoring_server.data.model.Score;
import ru.astondevs.evergreen.scoring_server.data.repository.FinancialReportRepository;
import ru.astondevs.evergreen.scoring_server.dto.FinancialDataBundleDto;
import ru.astondevs.evergreen.scoring_server.dto.request.FinancialDataRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.FinancialDataResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.FinancialDataMapper;
import ru.astondevs.evergreen.scoring_server.service.impl.FinancialDataServiceImpl;
import ru.astondevs.evergreen.scoring_server.util.FinancialDataCalculator;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FinancialDataServiceTest {

    @Mock
    private FinancialReportRepository repository;

    @Mock
    private FinancialDataCalculator calculator;

    @Mock
    private FinancialDataMapper mapper;

    @InjectMocks
    private FinancialDataServiceImpl service;

    @Test
    void getFinancialData_success() {
        UUID clientId = UUID.randomUUID();
        FinancialDataRequestDto request = new FinancialDataRequestDto(
                clientId,
                new BigDecimal("1000.00"),
                new BigDecimal("200.00"),
                new BigDecimal("150.00")
        );

        FinancialReport report = FinancialReport.builder().build();
        FinancialReportDate reportDate = FinancialReportDate.builder().build();
        Score score = Score.builder().build();

        FinancialDataBundleDto bundle = new FinancialDataBundleDto(report, reportDate, score);

        when(repository.findFullDataForFinancialDataByClientId(clientId))
                .thenReturn(Optional.of(bundle));

        BigDecimal calcResult = new BigDecimal("123.45");
        when(calculator.calculate(report, request)).thenReturn(calcResult);

        FinancialDataResponseDto expected = new FinancialDataResponseDto(
                clientId,
                calcResult,
                "success",
                "История операций по счетам рассчитана и сохранена в базе данных"
        );
        when(mapper.toFinancialDataResponseDto(request, calcResult)).thenReturn(expected);

        FinancialDataResponseDto actual = service.getFinancialData(request);

        assertEquals(expected, actual);
        assertEquals(new BigDecimal("1000.00"), reportDate.getRevenue());
        assertEquals(new BigDecimal("150.00"), reportDate.getProfit());
        assertEquals(calcResult, score.getFinancialReport());

        verify(repository).findFullDataForFinancialDataByClientId(clientId);
        verify(calculator).calculate(report, request);
        verify(mapper).toFinancialDataResponseDto(request, calcResult);
        verifyNoMoreInteractions(repository, calculator, mapper);
    }

    @Test
    void getFinancialData_dataForFinancialDataNotFound() {
        UUID clientId = UUID.randomUUID();
        FinancialDataRequestDto request = new FinancialDataRequestDto(
                clientId,
                new BigDecimal("1000.00"),
                new BigDecimal("200.00"),
                new BigDecimal("150.00")
        );

        when(repository.findFullDataForFinancialDataByClientId(clientId))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.getFinancialData(request));

        verify(repository).findFullDataForFinancialDataByClientId(clientId);
        verifyNoMoreInteractions(repository, calculator, mapper);
    }

}
