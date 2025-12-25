package ru.astondevs.evergreen.scoring_server.controller.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.astondevs.evergreen.scoring_server.controller.ScorePointController;
import ru.astondevs.evergreen.scoring_server.dto.response.ScorePointResponseDto;
import ru.astondevs.evergreen.scoring_server.service.ScorePointService;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("api/scoring/v1.0/")
@RequiredArgsConstructor
public class ScorePointControllerImpl implements ScorePointController {

    private final ScorePointService scorePointService;

    @GetMapping("category/{id}")
    public ResponseEntity<ScorePointResponseDto> getScorePoint(@PathVariable UUID id) {
        return ResponseEntity.ok(scorePointService.getScorePoint(id));
    }

}
