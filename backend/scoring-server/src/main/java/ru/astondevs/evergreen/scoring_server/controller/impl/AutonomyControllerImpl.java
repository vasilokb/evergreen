package ru.astondevs.evergreen.scoring_server.controller.impl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.astondevs.evergreen.scoring_server.controller.AutonomyController;
import ru.astondevs.evergreen.scoring_server.dto.request.AutonomyRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.AutonomyResponseDto;
import ru.astondevs.evergreen.scoring_server.service.AutonomyService;

@RestController
@RequestMapping("api/scoring/v1.0/")
@RequiredArgsConstructor
public class AutonomyControllerImpl implements AutonomyController {

    private final AutonomyService autonomyService;

    @PostMapping("/calculate-autonomy")
    public ResponseEntity<AutonomyResponseDto> calculateAutonomy(@RequestBody @Valid AutonomyRequestDto autonomyRequestDto) {
        return ResponseEntity.ok(autonomyService.calculateAutonomyService(autonomyRequestDto));
    }

}
