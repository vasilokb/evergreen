package ru.astondevs.evergreen.scoring_server.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.astondevs.evergreen.scoring_server.data.model.Client;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.data.repository.ClientRepository;
import ru.astondevs.evergreen.scoring_server.data.repository.FinancialReportRepository;
import ru.astondevs.evergreen.scoring_server.dto.request.ProfitabilityRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.request.TurnoverRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.ProfitabilityResponseDto;
import ru.astondevs.evergreen.scoring_server.dto.response.TurnoverResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.FinancialReportMapper;
import ru.astondevs.evergreen.scoring_server.service.impl.FinancialReportServiceImpl;
import java.math.BigDecimal;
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
public class FinancialReportServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private FinancialReportRepository financialReportRepository;

    @Mock
    private FinancialReportMapper financialReportMapper;

    @InjectMocks
    private FinancialReportServiceImpl financialReportService;

    private final UUID clientId = UUID.randomUUID();

    private ProfitabilityRequestDto createRequestDto(String profit, String averageValue) {
        return new ProfitabilityRequestDto(clientId, profit, averageValue);
    }

    private ProfitabilityResponseDto createResponseDto(String profitability) {
        return new ProfitabilityResponseDto(profitability);
    }

    @Test
    void calculateProfitability_ShouldUpdateAndReturnDto_WhenClientAndReportFound() {
        var requestDto = createRequestDto("100", "200");
        var client = mock(Client.class);
        var report = mock(FinancialReport.class);
        var updatedReport = mock(FinancialReport.class);
        var expectedDto = createResponseDto("0.5000");

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client));
        when(financialReportRepository.findByClientId(clientId)).thenReturn(Optional.of(report));
        when(financialReportRepository.save(report)).thenReturn(updatedReport);
        when(financialReportMapper.toProfitabilityResponseDto(updatedReport)).thenReturn(expectedDto);

        var result = financialReportService.calculateProfitability(requestDto);

        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(financialReportRepository).save(report);
        verify(financialReportMapper).toProfitabilityResponseDto(updatedReport);
    }

    @Test
    void calculateProfitability_ShouldCreateNewReportAndReturnDto_WhenClientFoundAndReportNotFound() {
        var requestDto = createRequestDto("100", "200");
        var client = mock(Client.class);
        var newReport = mock(FinancialReport.class);
        var savedReport = mock(FinancialReport.class);
        var expectedDto = createResponseDto("0.5000");

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client));
        when(financialReportRepository.findByClientId(clientId)).thenReturn(Optional.empty());
        when(financialReportRepository.save(any(FinancialReport.class))).thenReturn(savedReport);
        when(financialReportMapper.toProfitabilityResponseDto(savedReport)).thenReturn(expectedDto);

        var result = financialReportService.calculateProfitability(requestDto);

        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(financialReportRepository).save(any(FinancialReport.class));
        verify(financialReportMapper).toProfitabilityResponseDto(savedReport);
    }

    @Test
    void calculateProfitability_ShouldThrowException_WhenClientNotFound() {
        var requestDto = createRequestDto("100", "200");

        when(clientRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                financialReportService.calculateProfitability(requestDto)
        );
        verify(clientRepository).findById(any());
    }

    @Test
    void calculateProfitability_ShouldCallSaveOnNewReport() {
        var requestDto = createRequestDto("100", "200");
        var client = mock(Client.class);
        var newReport = mock(FinancialReport.class);
        var dto = createResponseDto("0.5000");

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client));
        when(financialReportRepository.findByClientId(clientId)).thenReturn(Optional.empty());
        when(financialReportRepository.save(any(FinancialReport.class))).thenReturn(newReport);
        when(financialReportMapper.toProfitabilityResponseDto(newReport)).thenReturn(dto);

        var result = financialReportService.calculateProfitability(requestDto);

        assertNotNull(result);
        assertEquals(dto, result);
        verify(financialReportRepository).save(any(FinancialReport.class));
    }

    @Test
    void calculateProfitability_ShouldCalculateCorrectly() {
        var requestDto = new ProfitabilityRequestDto(clientId, "100", "200");
        var client = mock(Client.class);
        var newReport = mock(FinancialReport.class);
        var dto = new ProfitabilityResponseDto("0.5000");

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client));
        when(financialReportRepository.findByClientId(clientId)).thenReturn(Optional.empty());
        when(financialReportRepository.save(any(FinancialReport.class))).thenReturn(newReport);
        when(financialReportMapper.toProfitabilityResponseDto(newReport)).thenReturn(dto);

        var result = financialReportService.calculateProfitability(requestDto);

        assertNotNull(result);
        assertEquals("0.5000", result.profitability());
    }

    @Test
    void calculateTurnover_ShouldUpdateAndReturnDto_WhenClientAndReportFound() {
        var requestDto = new TurnoverRequestDto(clientId, BigDecimal.valueOf(300), BigDecimal.valueOf(100));
        var client = mock(Client.class);
        var report = mock(FinancialReport.class);
        var updatedReport = mock(FinancialReport.class);
        var expectedDto = new TurnoverResponseDto(UUID.randomUUID().toString(), "3.0000");

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client));
        when(financialReportRepository.findByClientId(clientId)).thenReturn(Optional.of(report));
        when(financialReportRepository.save(report)).thenReturn(updatedReport);
        when(financialReportMapper.toTurnoverResponseDto(updatedReport)).thenReturn(expectedDto);

        var result = financialReportService.calculateTurnover(requestDto);

        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(financialReportRepository).save(report);
        verify(financialReportMapper).toTurnoverResponseDto(updatedReport);
    }

    @Test
    void calculateTurnover_ShouldCreateNewReportAndReturnDto_WhenClientFoundButReportNotFound() {
        var requestDto = new TurnoverRequestDto(clientId, BigDecimal.valueOf(300), BigDecimal.valueOf(100));
        var client = mock(Client.class);
        var savedReport = mock(FinancialReport.class);
        var expectedDto = new TurnoverResponseDto(UUID.randomUUID().toString(), "3.0000");

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client));
        when(financialReportRepository.findByClientId(clientId)).thenReturn(Optional.empty());
        when(financialReportRepository.save(any(FinancialReport.class))).thenReturn(savedReport);
        when(financialReportMapper.toTurnoverResponseDto(savedReport)).thenReturn(expectedDto);

        var result = financialReportService.calculateTurnover(requestDto);

        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(financialReportRepository).save(any(FinancialReport.class));
    }

    @Test
    void calculateTurnover_ShouldThrowException_WhenClientNotFound() {
        var requestDto = new TurnoverRequestDto(UUID.randomUUID(), BigDecimal.valueOf(600), BigDecimal.valueOf(200));

        when(clientRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                financialReportService.calculateTurnover(requestDto)
        );
        verify(clientRepository).findById(any());
    }

    @Test
    void calculateTurnover_ShouldCalculateCorrectly() {
        var requestDto = new TurnoverRequestDto(clientId, BigDecimal.valueOf(600), BigDecimal.valueOf(200));
        var client = mock(Client.class);
        var newReport = mock(FinancialReport.class);
        var dto = new TurnoverResponseDto(UUID.randomUUID().toString(), "3.0000");

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client));
        when(financialReportRepository.findByClientId(clientId)).thenReturn(Optional.empty());
        when(financialReportRepository.save(any(FinancialReport.class))).thenReturn(newReport);
        when(financialReportMapper.toTurnoverResponseDto(newReport)).thenReturn(dto);

        var result = financialReportService.calculateTurnover(requestDto);

        assertNotNull(result);
        assertEquals("3.0000", result.turnover());
    }

}
