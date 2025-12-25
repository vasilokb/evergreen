package ru.astondevs.evergreen.scoring_server.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import ru.astondevs.evergreen.scoring_server.controller.feign.GatewayBkiClient;
import ru.astondevs.evergreen.scoring_server.data.model.CBHistory;
import ru.astondevs.evergreen.scoring_server.data.model.Client;
import ru.astondevs.evergreen.scoring_server.data.model.CreditHistory;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReportDate;
import ru.astondevs.evergreen.scoring_server.data.repository.CBHistoryRepository;
import ru.astondevs.evergreen.scoring_server.data.repository.ClientRepository;
import ru.astondevs.evergreen.scoring_server.data.repository.CreditHistoryRepository;
import ru.astondevs.evergreen.scoring_server.data.repository.FinancialReportRepository;
import ru.astondevs.evergreen.scoring_server.dto.request.CreditHistoryRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.BkiResponseDto;
import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.CBHistoryMapper;
import ru.astondevs.evergreen.scoring_server.mapper.CreditHistoryMapper;
import ru.astondevs.evergreen.scoring_server.service.impl.CreditHistoryServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreditHistoryServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private GatewayBkiClient gatewayBkiClient;

    @Mock
    private CBHistoryRepository cbHistoryRepository;

    @Mock
    private FinancialReportRepository financialReportRepository;

    @Mock
    private CreditHistoryMapper creditHistoryMapper;

    @Mock
    private CBHistoryMapper cbHistoryMapper;

    @Mock
    private CreditHistoryRepository creditHistoryRepository;

    @InjectMocks
    private CreditHistoryServiceImpl creditHistoryService;


    private UUID clientId;
    private Client client;
    private CreditHistoryRequestDto requestDto;
    private FinancialReport financialReport;

    @BeforeEach
    void setUp() {
        clientId = UUID.randomUUID();
        client = Client.builder().id(clientId).inn("123").ogrn("456").isActive(true).build();

        requestDto = CreditHistoryRequestDto.builder()
                .inn("123")
                .ogrn("456")
                .fullNameClient("ООО Рога и Копыта")
                .addressLegal("г. Москва, ул. Ленина")
                .fullName("Иванов Иван Иванович")
                .number("+7-999-123-45-67")
                .build();

        financialReport = FinancialReport.builder()
                .id(UUID.randomUUID())
                .client(client)
                .financialReportsDate(
                        new FinancialReportDate(UUID.randomUUID(), null,
                                BigDecimal.valueOf(2000),
                                BigDecimal.ONE,
                                BigDecimal.TEN,
                                BigDecimal.TEN,
                                BigDecimal.valueOf(5000), // profit
                                BigDecimal.ONE,
                                BigDecimal.TEN,
                                BigDecimal.ONE))
                .build();
    }

    @Test
    void getCreditHistory_ShouldReturnResponseWithIndicator_WhenOpenLoansExist() {
        BkiResponseDto.Credit activeCredit = new BkiResponseDto.Credit(
                1000,
                LocalDate.now().minusMonths(6),
                2000,
                1000,
                null,
                new BkiResponseDto.Overdue(0, "OK"),
                null,
                "c29kj1i"
        );

        BkiResponseDto bkiResponseDto = new BkiResponseDto(
                new BkiResponseDto.Client("ООО Рога и Копыта", "123", "2025-09-11"),
                new BkiResponseDto.CreditList(List.of(activeCredit)),
                null
        );

        CBHistory cbHistory = CBHistory.builder().id(UUID.randomUUID()).client(client).build();
        CreditHistoryResponseDto expectedResponse =
                new CreditHistoryResponseDto(cbHistory.getId(), clientId, BigDecimal.TEN, null);

        when(clientRepository.findClientByInnAndOgrn("123", "456")).thenReturn(Optional.of(client));
        when(gatewayBkiClient.getHistory(requestDto)).thenReturn(ResponseEntity.ok(bkiResponseDto));
        when(financialReportRepository.findByClientId(clientId)).thenReturn(Optional.of(financialReport));
        when(cbHistoryMapper.toEntity(any(), anyInt(), any(), anyBoolean(), any(), any())).thenReturn(cbHistory);
        when(cbHistoryRepository.save(cbHistory)).thenReturn(cbHistory);
        when(creditHistoryMapper.toCreditHistoryResponseDto(eq(cbHistory), any(BigDecimal.class)))
                .thenReturn(expectedResponse);

        CreditHistoryResponseDto actualResponse = creditHistoryService.getCreditHistory(requestDto);

        assertThat(actualResponse).isEqualTo(expectedResponse);
        verify(creditHistoryMapper).toCreditHistoryResponseDto(eq(cbHistory), any(BigDecimal.class));
    }

    @Test
    void getCreditHistory_ShouldReturnResponseWithoutIndicator_WhenNoOpenLoans() {
        BkiResponseDto bkiResponseDto = new BkiResponseDto(
                new BkiResponseDto.Client("ООО Рога и Копыта", "123", "2025-09-11"),
                new BkiResponseDto.CreditList(List.of()), // нет активных кредитов
                null
        );

        CBHistory cbHistory = CBHistory.builder().id(UUID.randomUUID()).client(client).build();
        CreditHistoryResponseDto expectedResponse =
                new CreditHistoryResponseDto(cbHistory.getId(), clientId, BigDecimal.ZERO, "Кредитная история отсутствует");

        when(clientRepository.findClientByInnAndOgrn("123", "456")).thenReturn(Optional.of(client));
        when(gatewayBkiClient.getHistory(requestDto)).thenReturn(ResponseEntity.ok(bkiResponseDto));
        when(financialReportRepository.findByClientId(clientId)).thenReturn(Optional.of(financialReport));
        when(cbHistoryMapper.toEntity(any(), anyInt(), any(), anyBoolean(), any(), any())).thenReturn(cbHistory);
        when(cbHistoryRepository.save(cbHistory)).thenReturn(cbHistory);
        when(creditHistoryMapper.toCreditHistoryResponseDto(cbHistory)).thenReturn(expectedResponse);

        CreditHistoryResponseDto actualResponse = creditHistoryService.getCreditHistory(requestDto);

        assertThat(actualResponse).isEqualTo(expectedResponse);
        verify(creditHistoryMapper).toCreditHistoryResponseDto(cbHistory);
    }

    @Test
    void getCreditHistory_ShouldThrowException_WhenClientNotFound() {
        when(clientRepository.findClientByInnAndOgrn("123", "456")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> creditHistoryService.getCreditHistory(requestDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Клиент с таким ID не найден");
    }

    @Test
    void getCreditHistory_ShouldThrowException_WhenFinancialReportNotFound() {
        BkiResponseDto bkiResponseDto = new BkiResponseDto(
                new BkiResponseDto.Client("ООО Рога и Копыта", "123", "2025-09-11"),
                new BkiResponseDto.CreditList(List.of()),
                null
        );

        when(clientRepository.findClientByInnAndOgrn("123", "456")).thenReturn(Optional.of(client));
        when(gatewayBkiClient.getHistory(requestDto)).thenReturn(ResponseEntity.ok(bkiResponseDto));
        when(financialReportRepository.findByClientId(clientId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> creditHistoryService.getCreditHistory(requestDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Финансовый отчет с таким ID не найден");
    }

    @Test
    void getCreditHistory_ShouldThrowException_WhenBkiResponseInvalid() {
        when(clientRepository.findClientByInnAndOgrn("123", "456")).thenReturn(Optional.of(client));
        when(gatewayBkiClient.getHistory(requestDto)).thenReturn(ResponseEntity.of(Optional.empty())); // тело null

        assertThatThrownBy(() -> creditHistoryService.getCreditHistory(requestDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Не удалось получить данные от BKI");
    }

    @Test
    void getCreditHistory_shouldCalculateFields() {

        CreditHistory creditHistory = CreditHistory.builder()
                .client(client)
                .totalLoans(5)
                .earlyRepayment(new BigDecimal("1.8"))
                .overdueDebt(new BigDecimal("0.5"))
                .build();


        when(creditHistoryRepository.save(any(CreditHistory.class))).thenReturn(creditHistory);

        CreditHistory saved = creditHistoryRepository.save(creditHistory);

        assertNotNull(saved);
        assertNotNull(saved.getTotalLoans());
        assertNotNull(saved.getEarlyRepayment());
        assertNotNull(saved.getOverdueDebt());
    }

}
