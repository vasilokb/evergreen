package ru.astondevs.evergreen.scoring_server.controller.impl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.astondevs.evergreen.scoring_server.controller.FinancialDataController;
import ru.astondevs.evergreen.scoring_server.dto.request.FinancialDataRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.FinancialDataResponseDto;
import ru.astondevs.evergreen.scoring_server.service.FinancialDataService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/scoring/v1.0")
public class FinancialDataControllerImpl implements FinancialDataController {

    private final FinancialDataService financialDataService;

    @PostMapping("financial-data")
    public ResponseEntity<FinancialDataResponseDto> getFinancialData(@RequestBody @Valid FinancialDataRequestDto financialDataRequestDto) {
        return ResponseEntity.ok(financialDataService.getFinancialData(financialDataRequestDto));
    }

}
