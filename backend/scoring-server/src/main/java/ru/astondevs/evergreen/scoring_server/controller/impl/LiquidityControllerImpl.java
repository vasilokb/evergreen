package ru.astondevs.evergreen.scoring_server.controller.impl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.astondevs.evergreen.scoring_server.controller.LiquidityController;
import ru.astondevs.evergreen.scoring_server.dto.request.LiquidityRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.LiquidityResponseDto;
import ru.astondevs.evergreen.scoring_server.service.LiquidityService;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/scoring/v1.0/")
public class LiquidityControllerImpl implements LiquidityController {

    private final LiquidityService liquidityService;

    @PostMapping("calculate-liquidity")
    public ResponseEntity<LiquidityResponseDto> getLiquidity(@RequestBody @Valid LiquidityRequestDto liquidityRequestDto) {
        return ResponseEntity.ok(liquidityService.getLiquidity(liquidityRequestDto));
    }

}
