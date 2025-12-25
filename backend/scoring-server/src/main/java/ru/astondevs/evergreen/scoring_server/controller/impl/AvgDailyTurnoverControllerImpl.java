package ru.astondevs.evergreen.scoring_server.controller.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import ru.astondevs.evergreen.scoring_server.controller.AvgDailyTurnoverController;
import ru.astondevs.evergreen.scoring_server.dto.response.AvgDailyTurnoverResponseDto;
import ru.astondevs.evergreen.scoring_server.service.AvgDailyTurnoverService;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AvgDailyTurnoverControllerImpl implements AvgDailyTurnoverController {

    private final AvgDailyTurnoverService avgDailyTurnoverService;

    @Override
    public ResponseEntity<AvgDailyTurnoverResponseDto> getAverageDailyTurnover(@PathVariable UUID clientId) {
        AvgDailyTurnoverResponseDto responseDto = avgDailyTurnoverService.calculateAvgDailyTurnover(clientId);
        return ResponseEntity.ok(responseDto);
    }

}
