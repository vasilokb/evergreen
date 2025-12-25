package aston.lab.employeeserver.controller.impl;

import aston.lab.employeeserver.controller.PositionController;
import aston.lab.employeeserver.dto.response.PositionsResponseDto;
import aston.lab.employeeserver.service.PositionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1.0/employees/positions")
@RequiredArgsConstructor
public class PositionControllerImpl implements PositionController {

    private final PositionService positionService;

    @GetMapping
    @Override
    public ResponseEntity<PositionsResponseDto> getAllPositions() {
        return ResponseEntity.ok(positionService.getAllPositions());
    }

}
