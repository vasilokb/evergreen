package aston.lab.limitserver.controller;

import aston.lab.limitserver.api.LimitApi;
import aston.lab.limitserver.config.constant.HeaderName;
import aston.lab.limitserver.dto.ApprovedAmountResponseDto;
import aston.lab.limitserver.dto.ApprovedRateResponseDto;
import aston.lab.limitserver.dto.ApprovedTermMonthsResponseDto;
import aston.lab.limitserver.dto.DecisionStatusRequestDto;
import aston.lab.limitserver.dto.DecisionStatusResponseDto;
import aston.lab.limitserver.dto.EnrichStatusRequestDto;
import aston.lab.limitserver.dto.LimitInfoResponseDto;
import aston.lab.limitserver.dto.LimitSpecificInfoResponseDto;
import aston.lab.limitserver.dto.LoanLimitRemainingAmountResponseDto;
import aston.lab.limitserver.dto.LoanLimitUpdateRemainingAmountRequestDto;
import aston.lab.limitserver.dto.LoanRequestApprovedStatusResponseDto;
import aston.lab.limitserver.dto.LoanRequestIdDto;
import aston.lab.limitserver.dto.LoanRequestIdsDto;
import aston.lab.limitserver.service.CalculateLimitService;
import aston.lab.limitserver.service.LimitServerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class LimitServerController implements LimitApi {

    private final LimitServerService limitServerService;
    private final CalculateLimitService calculateLimitService;

    @Override
    public ResponseEntity<List<LimitInfoResponseDto>> getLimitInfoByLoanRequestIds(
            @Valid @RequestBody LoanRequestIdsDto loanRequestIdsDto) {
        return ResponseEntity.ok(limitServerService.getLimitInfoByLoanRequestId(loanRequestIdsDto));
    }

    @Override
    public ResponseEntity<ApprovedAmountResponseDto> calculateLimit(
            @Valid @RequestBody LoanRequestIdDto requestId) {
        return ResponseEntity.ok(
                calculateLimitService.calculateLimit(requestId.getLoanRequestId()));
    }

    @Override
    public ResponseEntity<ApprovedTermMonthsResponseDto> calculateTermMonths(
            UUID xSagaID, LoanRequestIdDto loanRequestIdDto) {
        return ResponseEntity.ok()
                .header(HeaderName.X_SAGA_ID, xSagaID.toString())
                .body(calculateLimitService.calculateTermMonth(
                        loanRequestIdDto.getLoanRequestId()));
    }

    @Override
    public ResponseEntity<ApprovedRateResponseDto> calculateRate(
            @NotNull @RequestHeader(value = "X-Saga-ID", required = true) UUID xSagaID,
            @Valid @RequestBody LoanRequestIdDto requestId) {
        return ResponseEntity.ok(calculateLimitService.calculateRate(requestId.getLoanRequestId()));
    }

    @Override
    public ResponseEntity<DecisionStatusResponseDto> statusPatch(
            @Valid @RequestBody DecisionStatusRequestDto decisionStatusRequestDto) {
        return ResponseEntity.ok(limitServerService.changeStatus(decisionStatusRequestDto));
    }

    @Override
    public ResponseEntity<LoanLimitRemainingAmountResponseDto> updateBalanceLoanLimit(
            @Valid @RequestBody
                    LoanLimitUpdateRemainingAmountRequestDto
                            loanLimitUpdateRemainingAmountRequestDto) {
        return ResponseEntity.ok(calculateLimitService.calculateAmountSubRequest(
                loanLimitUpdateRemainingAmountRequestDto));
    }

    @Override
    public ResponseEntity<LoanRequestApprovedStatusResponseDto> enrichStatus(
            EnrichStatusRequestDto enrichStatusRequestDto) {
        return ResponseEntity.ok(limitServerService.enrichStatus(enrichStatusRequestDto));
    }

    @Override
    public ResponseEntity<LimitSpecificInfoResponseDto> getLimitInfo(
            @PathVariable UUID limitId, @RequestHeader(name = "X-Request-ID") UUID requestId) {
        return ResponseEntity.ok(limitServerService.getLimitInfo(limitId));
    }
}
