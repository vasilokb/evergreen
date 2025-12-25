package ru.astondevs.evergreen.scoring_server.service;

import ru.astondevs.evergreen.scoring_server.dto.request.LiquidityRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.LiquidityResponseDto;

public interface LiquidityService {

    LiquidityResponseDto getLiquidity(LiquidityRequestDto liquidityRequestDto);

}
