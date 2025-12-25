package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.controller.PositionController;
import aston.lab.authorizationserver.dto.response.PositionsResponseDto;
import aston.lab.authorizationserver.service.PositionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/v1.0/employees/position")
@RestController
@RequiredArgsConstructor
public class PositionControllerImpl implements PositionController {

    private final PositionService positionService;

    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<PositionsResponseDto> getAllPositions() {
        return ResponseEntity.ok(positionService.getAllPositions());
    }

}
