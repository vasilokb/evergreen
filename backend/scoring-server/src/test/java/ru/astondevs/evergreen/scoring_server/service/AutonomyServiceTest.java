package ru.astondevs.evergreen.scoring_server.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.data.repository.FinancialReportRepository;
import ru.astondevs.evergreen.scoring_server.dto.request.AutonomyRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.AutonomyResponseDto;
import ru.astondevs.evergreen.scoring_server.mapper.AutonomyMapper;
import ru.astondevs.evergreen.scoring_server.service.impl.AutonomyServiceImpl;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class AutonomyServiceTest {

    @Mock
    private AutonomyMapper autonomyMapper;

    @InjectMocks
    private AutonomyServiceImpl autonomyService;

    @Mock
    private FinancialReportRepository financialReportRepository;

    @Test
    void getCalculateAutonomy_ShouldReturnDto_WhenDataValid() {
        var clientId = UUID.fromString("8f278ff9-c01f-4163-a9bc-0d7bbb456eca");
        var autonomyRequestDto = AutonomyRequestDto.builder()
                .clientId(clientId)
                .equity(BigDecimal.valueOf(77.03))
                .balanceCurrency(BigDecimal.valueOf(77.03))
                .build();

        var financialReport = mock(FinancialReport.class);
        var savedFinancialReport = mock(FinancialReport.class);
        var expectedResponse = new AutonomyResponseDto(UUID.fromString("8f278ff9-c01f-4163-a9bc-0d7bbb456eca"),
                BigDecimal.valueOf(1));

        when(financialReportRepository.findByClientId(clientId))
                .thenReturn(Optional.of(financialReport));

        when(financialReportRepository.save(financialReport))
                .thenReturn(savedFinancialReport);

        when(autonomyMapper.toAutonomyResponseDto(savedFinancialReport))
                .thenReturn(expectedResponse);

        var result = autonomyService.calculateAutonomyService(autonomyRequestDto);

        assertNotNull(result);
        assertEquals(expectedResponse, result);

        verify(financialReportRepository).save(financialReport);
        verify(financialReport).setAutonomy(any(BigDecimal.class));
    }

}
