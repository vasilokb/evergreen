package ru.astondevs.evergreen.scoring_server.controller.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.astondevs.evergreen.scoring_server.controller.PreliminaryDecisionNotificationController;
import ru.astondevs.evergreen.scoring_server.dto.response.PreliminaryDecisionNotificationResponseDto;
import ru.astondevs.evergreen.scoring_server.service.PreliminaryDecisionNotificationService;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/scoring/v1.0/")
public class PreliminaryDecisionNotificationControllerImpl implements PreliminaryDecisionNotificationController {

    private final PreliminaryDecisionNotificationService preliminaryDecisionNotificationService;

    @GetMapping("scorepoint/{clientId}")
    public ResponseEntity<PreliminaryDecisionNotificationResponseDto> getPreliminaryDecisionNotification(@PathVariable UUID clientId) {
        return ResponseEntity.ok(preliminaryDecisionNotificationService.getPreliminaryDecisionNotification(clientId));
    }

}
