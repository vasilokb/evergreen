package ru.astondevs.evergreen.scoring_server.service;

import jakarta.persistence.Tuple;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.astondevs.evergreen.scoring_server.controller.feign.GatewayLoanDealClient;
import ru.astondevs.evergreen.scoring_server.data.model.CreditHistory;
import ru.astondevs.evergreen.scoring_server.data.model.CreditHistoryDate;
import ru.astondevs.evergreen.scoring_server.data.repository.CreditHistoryRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.LoanDealEarlyRepaymentResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.service.impl.EarlyRepaymentServiceImpl;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EarlyRepaymentServiceTest {

    @Mock
    private CreditHistoryRepository creditHistoryRepository;

    @Mock
    private GatewayLoanDealClient gatewayLoanDealClient;

    @InjectMocks
    private EarlyRepaymentServiceImpl earlyRepaymentService;

    @Test
    void getEarlyRepayment_shouldUpdateCreditHistory_whenDataExists() {
        UUID clientId = UUID.randomUUID();
        CreditHistory creditHistory = new CreditHistory();

        CreditHistoryDate chd1 = new CreditHistoryDate();
        chd1.setCreditNumber("ABC");
        CreditHistoryDate chd2 = new CreditHistoryDate();
        chd2.setCreditNumber("DEF");

        Tuple tuple1 = mock(Tuple.class);
        when(tuple1.get("creditHistory", CreditHistory.class)).thenReturn(creditHistory);
        when(tuple1.get("creditHistoryDate", CreditHistoryDate.class)).thenReturn(chd1);

        Tuple tuple2 = mock(Tuple.class);
        when(tuple2.get("creditHistoryDate", CreditHistoryDate.class)).thenReturn(chd2);

        when(creditHistoryRepository.findCreditHistoryWithDates(clientId)).thenReturn(List.of(tuple1, tuple2));

        LoanDealEarlyRepaymentResponseDto.LoanData loan1 =
                new LoanDealEarlyRepaymentResponseDto.LoanData("ABC", 12, 6);
        LoanDealEarlyRepaymentResponseDto.LoanData loan2 =
                new LoanDealEarlyRepaymentResponseDto.LoanData("DEF",10, 5);

        LoanDealEarlyRepaymentResponseDto responseDto =
                new LoanDealEarlyRepaymentResponseDto(clientId, List.of(loan1, loan2));

        when(gatewayLoanDealClient.getDataForEarlyRepayment(clientId)).thenReturn(ResponseEntity.ok(responseDto));

        earlyRepaymentService.getEarlyRepayment(clientId);

        assertThat(creditHistory.getEarlyRepayment()).isEqualByComparingTo(new BigDecimal("4.00"));

        assertThat(chd1.getLoanTerm()).isEqualTo(12);
        assertThat(chd1.getRealLoanTerm()).isEqualTo(6);
        assertThat(chd2.getLoanTerm()).isEqualTo(10);
        assertThat(chd2.getRealLoanTerm()).isEqualTo(5);

        verify(creditHistoryRepository).findCreditHistoryWithDates(clientId);
        verify(gatewayLoanDealClient).getDataForEarlyRepayment(clientId);
    }

    @Test
    void getEarlyRepayment_shouldThrow_whenNoCreditHistory() {
        UUID clientId = UUID.randomUUID();
        when(creditHistoryRepository.findCreditHistoryWithDates(clientId)).thenReturn(List.of());

        LoanDealEarlyRepaymentResponseDto responseDto = new LoanDealEarlyRepaymentResponseDto(clientId, List.of(
                new LoanDealEarlyRepaymentResponseDto.LoanData("ABC", 12, 6)));
        when(gatewayLoanDealClient.getDataForEarlyRepayment(clientId)).thenReturn(ResponseEntity.ok(responseDto));

        assertThatThrownBy(() -> earlyRepaymentService.getEarlyRepayment(clientId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("CreditHistory");
    }

    @Test
    void getEarlyRepayment_shouldThrow_whenNoCreditHistoryDates() {
        UUID clientId = UUID.randomUUID();
        CreditHistory ch = new CreditHistory();

        Tuple tuple = mock(Tuple.class);
        when(tuple.get("creditHistory", CreditHistory.class)).thenReturn(ch);
        when(tuple.get("creditHistoryDate", CreditHistoryDate.class)).thenReturn(null);

        when(creditHistoryRepository.findCreditHistoryWithDates(clientId)).thenReturn(List.of(tuple));

        LoanDealEarlyRepaymentResponseDto responseDto = new LoanDealEarlyRepaymentResponseDto(clientId, List.of(
                new LoanDealEarlyRepaymentResponseDto.LoanData("ABC", 12, 6)));
        when(gatewayLoanDealClient.getDataForEarlyRepayment(clientId)).thenReturn(ResponseEntity.ok(responseDto));

        assertThatThrownBy(() -> earlyRepaymentService.getEarlyRepayment(clientId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("creditHistoryDate");
    }

    @Test
    void getEarlyRepayment_shouldThrow_whenResponseInvalid() {
        UUID clientId = UUID.randomUUID();

        when(gatewayLoanDealClient.getDataForEarlyRepayment(clientId)).thenReturn(null);

        assertThatThrownBy(() -> earlyRepaymentService.getEarlyRepayment(clientId))
                .isInstanceOf(ResourceNotFoundException.class);

        when(gatewayLoanDealClient.getDataForEarlyRepayment(clientId))
                .thenReturn(new ResponseEntity<>(null, HttpStatus.OK));

        assertThatThrownBy(() -> earlyRepaymentService.getEarlyRepayment(clientId))
                .isInstanceOf(ResourceNotFoundException.class);

        when(gatewayLoanDealClient.getDataForEarlyRepayment(clientId)).thenReturn(new ResponseEntity<>(
                new LoanDealEarlyRepaymentResponseDto(clientId, List.of()),
                HttpStatus.INTERNAL_SERVER_ERROR));

        assertThatThrownBy(() -> earlyRepaymentService.getEarlyRepayment(clientId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

}
