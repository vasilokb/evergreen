package ru.astondevs.evergreen.scoring_server.service;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import ru.astondevs.evergreen.scoring_server.controller.feign.GatewayCurrentAccountClient;
import ru.astondevs.evergreen.scoring_server.data.model.AccountHistory;
import ru.astondevs.evergreen.scoring_server.data.repository.AccountHistoryRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.AccountOperationsResponseDTO;
import ru.astondevs.evergreen.scoring_server.dto.response.AvgDailyTurnoverResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.service.impl.AvgDailyTurnoverServiceImpl;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AvgDailyTurnoverServiceImplTest {

    @Mock
    private AccountHistoryRepository accountHistoryRepository;

    @Mock
    private GatewayCurrentAccountClient gatewayCurrentAccountClient;

    @InjectMocks
    private AvgDailyTurnoverServiceImpl avgDailyTurnoverService;

    private final UUID clientId = UUID.randomUUID();


    @Test
    void calculateAvgDailyTurnover_ShouldReturnResponse_WhenDataExists() {

        AccountOperationsResponseDTO operations = new AccountOperationsResponseDTO(
                clientId,
                new BigDecimal("1000.00"),
                new BigDecimal("500.00"),
                365L,
                "success"  );

        ResponseEntity<AccountOperationsResponseDTO> response = ResponseEntity.ok(operations);

        when(gatewayCurrentAccountClient.getAccountOperations(clientId)).thenReturn(response);
        when(accountHistoryRepository.findByClientId(clientId)).thenReturn(Optional.of(new AccountHistory()));
        when(accountHistoryRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        AvgDailyTurnoverResponseDto result = avgDailyTurnoverService.calculateAvgDailyTurnover(clientId);

        assertNotNull(result);
        assertEquals(clientId, result.clientId());
        assertEquals("success", result.status());
        assertTrue(result.averageDailyTurnover().matches("\\d+\\.\\d{2}"));
        verify(accountHistoryRepository).save(any(AccountHistory.class));
    }

    @Test
    void calculateAvgDailyTurnover_ShouldThrowException_WhenCurrentAccountReturns404() {

        ResponseEntity<AccountOperationsResponseDTO> response = ResponseEntity.notFound().build();

        when(gatewayCurrentAccountClient.getAccountOperations(clientId)).thenReturn(response);


        assertThrows(ResourceNotFoundException.class, () -> {
            avgDailyTurnoverService.calculateAvgDailyTurnover(clientId);
        });
    }


    @Test
    void calculateAvgDailyTurnover_ShouldThrowException_WhenBodyIsNull() {

        ResponseEntity<AccountOperationsResponseDTO> response = ResponseEntity.ok(null);

        when(gatewayCurrentAccountClient.getAccountOperations(clientId)).thenReturn(response);


        assertThrows(ResourceNotFoundException.class, () -> {
            avgDailyTurnoverService.calculateAvgDailyTurnover(clientId);
        });
    }


    @Test
    void calculateTurnover_ShouldReturnCorrectValue() {

        BigDecimal incomingAmount = new BigDecimal("1000");
        BigDecimal expenseAmount = new BigDecimal("500");

        String result = avgDailyTurnoverService.calculateTurnover(incomingAmount, expenseAmount);

        assertEquals("1.63", result);
    }

    @Test
    void saveTurnoverResult_ShouldCreateNew_WhenNotFound() {

        when(accountHistoryRepository.findByClientId(clientId)).thenReturn(Optional.empty());
        when(accountHistoryRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        avgDailyTurnoverService.saveTurnoverResult(clientId, "8.24");

        verify(accountHistoryRepository).save(any(AccountHistory.class));
    }

}
