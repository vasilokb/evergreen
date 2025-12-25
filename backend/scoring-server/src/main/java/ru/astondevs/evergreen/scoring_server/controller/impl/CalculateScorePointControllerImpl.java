package ru.astondevs.evergreen.scoring_server.controller.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.astondevs.evergreen.scoring_server.controller.CalculateScorePointController;
import ru.astondevs.evergreen.scoring_server.dto.response.CalculateScorePointResponseDto;
import ru.astondevs.evergreen.scoring_server.service.CalculateScorePointService;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("api/scoring/v1.0/")
@RequiredArgsConstructor
public class CalculateScorePointControllerImpl implements CalculateScorePointController {

    private final CalculateScorePointService calculateScorePointService;

    @PostMapping("scores/{clientId}")
    public ResponseEntity<CalculateScorePointResponseDto> calculateScorePoint(@PathVariable UUID clientId) {
        return ResponseEntity.ok(calculateScorePointService.calculateScorePoint(clientId));
    }

}
