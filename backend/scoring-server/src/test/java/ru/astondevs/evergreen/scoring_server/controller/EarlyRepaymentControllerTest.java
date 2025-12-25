package ru.astondevs.evergreen.scoring_server.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import ru.astondevs.evergreen.scoring_server.controller.impl.EarlyRepaymentControllerImpl;
import ru.astondevs.evergreen.scoring_server.service.EarlyRepaymentService;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doNothing;

@ExtendWith(MockitoExtension.class)
class EarlyRepaymentControllerTest {

    @Mock
    private EarlyRepaymentService earlyRepaymentService;

    @InjectMocks
    private EarlyRepaymentControllerImpl earlyRepaymentController;

    private final UUID clientId = UUID.randomUUID();

    @Test
    void getEarlyRepayment_ShouldReturnOk_WhenServiceExecutesSuccessfully() {
        doNothing().when(earlyRepaymentService).getEarlyRepayment(clientId);

        var response = earlyRepaymentController.getEarlyRepayment(clientId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());

        verify(earlyRepaymentService).getEarlyRepayment(clientId);
        verifyNoMoreInteractions(earlyRepaymentService);
    }

}
