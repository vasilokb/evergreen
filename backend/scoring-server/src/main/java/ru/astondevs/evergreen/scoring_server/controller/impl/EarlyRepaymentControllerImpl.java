package ru.astondevs.evergreen.scoring_server.controller.impl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.astondevs.evergreen.scoring_server.controller.EarlyRepaymentController;
import ru.astondevs.evergreen.scoring_server.service.EarlyRepaymentService;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/scoring/v1.0/")
public class EarlyRepaymentControllerImpl implements EarlyRepaymentController {

    private final EarlyRepaymentService earlyRepaymentService;

    @GetMapping("credit-history/EarlyRepayment/{clientId}")
    public ResponseEntity<Void> getEarlyRepayment(@PathVariable UUID clientId) {
        earlyRepaymentService.getEarlyRepayment(clientId);
        return ResponseEntity.ok().build();
    }

}
