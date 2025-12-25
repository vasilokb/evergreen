package aston.lab.limitserver.controller;

import aston.lab.limitserver.api.LimitCompensationApi;
import aston.lab.limitserver.dto.DeletedTermMonthsResponseDto;
import aston.lab.limitserver.dto.LoanLimitUpdateRemainingAmountRequestDto;
import aston.lab.limitserver.dto.MessageResponseDto;
import aston.lab.limitserver.dto.RateCancellationResponseDto;
import aston.lab.limitserver.service.LimitCompensationService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class LimitCompensationController implements LimitCompensationApi {

    private final LimitCompensationService limitCompensationService;

    @Override
    public ResponseEntity<DeletedTermMonthsResponseDto> deleteTermMonths(
            @RequestParam("loanRequestId") UUID id) {
        return ResponseEntity.ok(limitCompensationService.deleteLimitTermMonths(id));
    }

    @Override
    public ResponseEntity<MessageResponseDto> deleteApprovedAmount(UUID loanRequestId) {
        return ResponseEntity.ok(limitCompensationService.deleteLimitApprovedAmount(loanRequestId));
    }

    @Override
    public ResponseEntity<RateCancellationResponseDto> deleteLimitRate(@RequestParam UUID id) {
        return ResponseEntity.ok(limitCompensationService.cancelCalculateRate(id));
    }

    @Override
    public ResponseEntity<MessageResponseDto> returnBalanceLoanLimit(
            LoanLimitUpdateRemainingAmountRequestDto loanLimitUpdateRemainingAmountRequestDto) {
        // TODO: реализовать идемпотентность с помощью ключа в заголовке после описания аналитиками
        return ResponseEntity.ok(limitCompensationService.returnCalcBalance(
                loanLimitUpdateRemainingAmountRequestDto));
    }
}
