package ru.astondevs.evergreen.scoring_server.controller.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.astondevs.evergreen.scoring_server.controller.CashFlowRatioController;
import ru.astondevs.evergreen.scoring_server.service.CashFlowRatioService;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/scoring/v1.0/")
public class CashFlowRatioControllerImpl implements CashFlowRatioController {

    private final CashFlowRatioService cashFlowRatioService;

    @GetMapping("cashFlowRatio/{clientId}")
    public ResponseEntity<Void> getCashFlowRatio(@PathVariable UUID clientId) {
        cashFlowRatioService.getCashFlowRatio(clientId);
        return ResponseEntity.ok().build();
    }

}
