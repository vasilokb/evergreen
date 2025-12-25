package ru.astondevs.evergreen.scoring_server.controller.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.astondevs.evergreen.scoring_server.controller.CreditHistoryScoreController;
import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryScoreResponseDto;
import ru.astondevs.evergreen.scoring_server.service.CreditHistoryScoreService;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("api/scoring/v1.0/")
@RequiredArgsConstructor
public class CreditHistoryScoreControllerImpl implements CreditHistoryScoreController {

    private final CreditHistoryScoreService creditHistoryScoreService;

    @GetMapping("CreditHistory/{clientId}")
    public ResponseEntity<CreditHistoryScoreResponseDto> calculateCreditHistoryScore(@PathVariable UUID clientId) {
        return ResponseEntity.ok(creditHistoryScoreService.calculateCreditHistoryScore(clientId));
    }

}
