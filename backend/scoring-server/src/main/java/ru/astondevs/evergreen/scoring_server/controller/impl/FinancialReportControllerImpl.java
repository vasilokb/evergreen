package ru.astondevs.evergreen.scoring_server.controller.impl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.astondevs.evergreen.scoring_server.controller.FinancialReportController;
import ru.astondevs.evergreen.scoring_server.dto.request.ProfitabilityRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.request.TurnoverRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.ProfitabilityResponseDto;
import ru.astondevs.evergreen.scoring_server.dto.response.TurnoverResponseDto;
import ru.astondevs.evergreen.scoring_server.service.FinancialReportService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/scoring/v1.0")
public class FinancialReportControllerImpl implements FinancialReportController {

    private final FinancialReportService financialReportsService;

    @PostMapping("/calculate-profitability")
    public ResponseEntity<ProfitabilityResponseDto> calculateProfitability(@RequestBody @Valid ProfitabilityRequestDto profitabilityRequestDTO) {
        return ResponseEntity.ok(financialReportsService.calculateProfitability(profitabilityRequestDTO));
    }

    @PostMapping("/calculate-turnover")
    public ResponseEntity<TurnoverResponseDto> calculateTurnover(@RequestBody @Valid TurnoverRequestDto turnoverRequestDto) {
        return ResponseEntity.ok(financialReportsService.calculateTurnover(turnoverRequestDto));
    }

}
