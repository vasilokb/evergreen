package ru.astondevs.evergreen.scoring_server.controller.impl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.astondevs.evergreen.scoring_server.controller.CreditHistoryController;
import ru.astondevs.evergreen.scoring_server.dto.request.CreditHistoryRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryResponseDto;
import ru.astondevs.evergreen.scoring_server.service.CreditHistoryService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/scoring/v1.0")
public class CreditHistoryControllerImpl implements CreditHistoryController {

    private final CreditHistoryService creditHistoryService;

    @PostMapping("scoring/creditHistory")
    public ResponseEntity<CreditHistoryResponseDto> getCreditHistory(@RequestBody @Valid CreditHistoryRequestDto creditHistoryRequestDto) {

        return ResponseEntity.ok(creditHistoryService.getCreditHistory(creditHistoryRequestDto));
    }

}
