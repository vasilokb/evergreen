package ru.astondevs.evergreen.scoring_server.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import ru.astondevs.evergreen.scoring_server.controller.feign.GatewayBkiClient;
import ru.astondevs.evergreen.scoring_server.data.model.Client;
import ru.astondevs.evergreen.scoring_server.data.model.CreditHistory;
import ru.astondevs.evergreen.scoring_server.data.repository.CreditHistoryRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryBKIResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.service.impl.OverdueDebtUpdateServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class OverdueDebtUpdateServiceTest {

    @Mock
    private CreditHistoryRepository creditHistoryRepository;

    @Mock
    private GatewayBkiClient gatewayBkiClient;

    @InjectMocks
    private OverdueDebtUpdateServiceImpl overdueDebtUpdateService;

    private final String testInn = "1234";
    private final UUID clientId = UUID.randomUUID();
    private final LocalDateTime date = LocalDateTime.now();

    @Test
    void updateOverdueDebtForClient_ShouldUpdateOverdueDebt_WhenDataFound() {
        var bkiResponse = new CreditHistoryBKIResponseDto(
                clientId, 50, 25, 25, "active", date);
        var responseEntity = ResponseEntity.ok(bkiResponse);
        var client = mock(Client.class);
        var existingCreditHistory = new CreditHistory(
                clientId, client, 5, BigDecimal.TEN, BigDecimal.ZERO, new ArrayList<>());

        when(gatewayBkiClient.getCreditHistoryInn(testInn)).thenReturn(responseEntity);
        when(creditHistoryRepository.findByClientInn(testInn)).thenReturn(Optional.of(existingCreditHistory));
        when(creditHistoryRepository.save(existingCreditHistory)).thenReturn(existingCreditHistory);

        overdueDebtUpdateService.updateOverdueDebtForClient(testInn);

        assertEquals(new BigDecimal("50.00"), existingCreditHistory.getOverdueDebt());

        verify(gatewayBkiClient).getCreditHistoryInn(testInn);
        verify(creditHistoryRepository).findByClientInn(testInn);
        verify(creditHistoryRepository).save(existingCreditHistory);
    }

    @Test
    void updateOverdueDebtForClient_ShouldThrowException_WhenCreditHistoryNotFound() {
        var bkiResponse = new CreditHistoryBKIResponseDto(
                clientId, 50, 25, 25, "active", date);
        var responseEntity = ResponseEntity.ok(bkiResponse);

        when(gatewayBkiClient.getCreditHistoryInn(testInn)).thenReturn(responseEntity);
        when(creditHistoryRepository.findByClientInn(testInn)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> overdueDebtUpdateService.updateOverdueDebtForClient(testInn));

        assertEquals("Кредитная история не найдена", exception.getMessage());

        verify(gatewayBkiClient).getCreditHistoryInn(testInn);
        verify(creditHistoryRepository).findByClientInn(testInn);
        verify(creditHistoryRepository, never()).save(any());
    }

}
