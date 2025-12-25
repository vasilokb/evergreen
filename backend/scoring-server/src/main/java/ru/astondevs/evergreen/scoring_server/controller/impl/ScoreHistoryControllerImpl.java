package ru.astondevs.evergreen.scoring_server.controller.impl;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.astondevs.evergreen.scoring_server.controller.ScoreHistoryController;
import ru.astondevs.evergreen.scoring_server.dto.response.ScoreHistoryResponseDto;
import ru.astondevs.evergreen.scoring_server.service.ScoreHistoryService;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/scoring/v1.0/scores-history")
@RequiredArgsConstructor
public class ScoreHistoryControllerImpl implements ScoreHistoryController {

    private final ScoreHistoryService scoreHistoryService;

    @Override
    @GetMapping("/{clientId}")
    public ResponseEntity<List<ScoreHistoryResponseDto>> getScoreHistory(@PathVariable UUID clientId) {
        return ResponseEntity.ok(scoreHistoryService.getScoreHistory(clientId));
    }

}
