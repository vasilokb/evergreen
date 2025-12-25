package ru.astondevs.evergreen.scoring_server.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import ru.astondevs.evergreen.scoring_server.controller.impl.PreliminaryDecisionNotificationControllerImpl;
import ru.astondevs.evergreen.scoring_server.dto.response.PreliminaryDecisionNotificationResponseDto;
import ru.astondevs.evergreen.scoring_server.service.PreliminaryDecisionNotificationService;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreliminaryDecisionNotificationControllerTest {

    @Mock
    private PreliminaryDecisionNotificationService preliminaryDecisionNotificationService;

    @InjectMocks
    private PreliminaryDecisionNotificationControllerImpl preliminaryDecisionNotificationController;

    private final UUID clientId = UUID.randomUUID();

    @Test
    void getPreliminaryDecisionNotification_ShouldReturnDto_WhenServiceReturnsDto() {
        var expectedDto = new PreliminaryDecisionNotificationResponseDto(clientId, 7);

        when(preliminaryDecisionNotificationService.getPreliminaryDecisionNotification(clientId)).thenReturn(expectedDto);

        var response = preliminaryDecisionNotificationController.getPreliminaryDecisionNotification(clientId);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedDto, response.getBody());

        verify(preliminaryDecisionNotificationService).getPreliminaryDecisionNotification(clientId);
        verifyNoMoreInteractions(preliminaryDecisionNotificationService);
    }

}
