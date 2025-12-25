package ru.astondevs.evergreen.scoring_server.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import ru.astondevs.evergreen.scoring_server.controller.impl.CashFlowRatioControllerImpl;
import ru.astondevs.evergreen.scoring_server.service.CashFlowRatioService;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doNothing;

@ExtendWith(MockitoExtension.class)
class CashFlowRatioControllerTest {

    @Mock
    private CashFlowRatioService cashFlowRatioService;

    @InjectMocks
    private CashFlowRatioControllerImpl cashFlowRatioController;

    private final UUID clientId = UUID.randomUUID();

    @Test
    void getCashFlowRatio_ShouldReturnOk_WhenServiceExecutesSuccessfully() {
        doNothing().when(cashFlowRatioService).getCashFlowRatio(clientId);

        var response = cashFlowRatioController.getCashFlowRatio(clientId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());

        verify(cashFlowRatioService).getCashFlowRatio(clientId);
        verifyNoMoreInteractions(cashFlowRatioService);
    }

}
