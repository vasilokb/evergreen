package ru.astondevs.evergreen.scoring_server.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import ru.astondevs.evergreen.scoring_server.controller.impl.AutonomyControllerImpl;
import ru.astondevs.evergreen.scoring_server.dto.request.AutonomyRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.AutonomyResponseDto;
import ru.astondevs.evergreen.scoring_server.service.AutonomyService;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutonomyControllerTest {

    @Mock
    private AutonomyService autonomyService;

    @InjectMocks
    private AutonomyControllerImpl autonomyController;

    private final UUID clientId = UUID.randomUUID();

    @Test
    void calculateAutonomy_ShouldReturnDto_WhenServiceReturnsDto() {
        var requestDto = new AutonomyRequestDto(clientId, BigDecimal.TEN, BigDecimal.ONE);
        var expectedResponse = new AutonomyResponseDto(clientId, BigDecimal.TEN);

        when(autonomyService.calculateAutonomyService(requestDto)).thenReturn(expectedResponse);

        var response = autonomyController.calculateAutonomy(requestDto);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());

        verify(autonomyService).calculateAutonomyService(requestDto);
        verifyNoMoreInteractions(autonomyService);
    }

}
