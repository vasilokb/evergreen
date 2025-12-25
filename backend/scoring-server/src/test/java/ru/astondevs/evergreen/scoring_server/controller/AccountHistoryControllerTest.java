package ru.astondevs.evergreen.scoring_server.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import ru.astondevs.evergreen.scoring_server.controller.impl.AccountHistoryControllerImpl;
import ru.astondevs.evergreen.scoring_server.dto.response.AccountHistoryResponseDto;
import ru.astondevs.evergreen.scoring_server.service.AccountHistoryService;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountHistoryControllerTest {

    @Mock
    private AccountHistoryService accountHistoryService;

    @InjectMocks
    private AccountHistoryControllerImpl accountHistoryController;

    private final UUID clientId = UUID.randomUUID();

    @Test
    void getAccountHistory_ShouldReturnDto_WhenServiceReturnsDto() {
        var expectedDto = new AccountHistoryResponseDto(clientId, BigDecimal.TEN, "active", "qwerty");

        when(accountHistoryService.getAccountHistory(clientId)).thenReturn(expectedDto);

        var response = accountHistoryController.getAccountHistory(clientId);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedDto, response.getBody());

        verify(accountHistoryService).getAccountHistory(clientId);
        verifyNoMoreInteractions(accountHistoryService);
    }

}
