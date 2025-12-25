package ru.astondevs.evergreen.scoring_server.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import ru.astondevs.evergreen.scoring_server.controller.impl.LiquidityControllerImpl;
import ru.astondevs.evergreen.scoring_server.dto.request.LiquidityRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.LiquidityResponseDto;
import ru.astondevs.evergreen.scoring_server.service.LiquidityService;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LiquidityControllerTest {

    @Mock
    private LiquidityService liquidityService;

    @InjectMocks
    private LiquidityControllerImpl liquidityController;

    private final UUID clientId = UUID.randomUUID();

    @Test
    void getLiquidity_ShouldReturnDto_WhenServiceReturnsDto() {
        var requestDto = new LiquidityRequestDto(clientId, BigDecimal.TEN, BigDecimal.TEN);
        var expectedResponse = new LiquidityResponseDto("550e8400-e29b-41d4-a716-446655440000", BigDecimal.TEN);

        when(liquidityService.getLiquidity(requestDto)).thenReturn(expectedResponse);

        var response = liquidityController.getLiquidity(requestDto);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());

        verify(liquidityService).getLiquidity(requestDto);
        verifyNoMoreInteractions(liquidityService);
    }

}
