package aston.lab.limitserver.service.impl;

import aston.lab.limitserver.data.repository.LoanLimitRepository;
import aston.lab.limitserver.dto.DeletedTermMonthsResponseDto;
import aston.lab.limitserver.dto.LoanLimitUpdateRemainingAmountRequestDto;
import aston.lab.limitserver.dto.MessageResponseDto;
import aston.lab.limitserver.dto.RateCancellationResponseDto;
import aston.lab.limitserver.service.LimitCompensationService;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LimitCompensationServiceImpl implements LimitCompensationService {

    private final LoanLimitRepository loanLimitRepository;

    @Override
    @Transactional
    public DeletedTermMonthsResponseDto deleteLimitTermMonths(UUID loanRequestId) {
        loanLimitRepository.updateApprovedTermMonthsToZero(loanRequestId);
        return DeletedTermMonthsResponseDto.builder()
                .message("Срок кредита для заявки успешно отменен")
                .build();
    }

    @Override
    @Transactional
    public MessageResponseDto deleteLimitApprovedAmount(UUID loanRequestId) {
        loanLimitRepository.updateApprovedAmountToZero(loanRequestId);
        return new MessageResponseDto("Сумма рассчитанного кредитного лимита успешно удалена");
    }

    @Override
    @Transactional
    public RateCancellationResponseDto cancelCalculateRate(UUID loanRequestId) {
        loanLimitRepository.updateApprovedRateToZero(loanRequestId);
        return new RateCancellationResponseDto("Процентная ставка для заявки успешно отменена");
    }

    @Override
    @Transactional
    public MessageResponseDto returnCalcBalance(
            LoanLimitUpdateRemainingAmountRequestDto requestDto) {
        loanLimitRepository.rollbackRemainingAmount(
                requestDto.getLoanRequestId(),
                BigDecimal.valueOf(requestDto.getSubRequestAmount()));
        return MessageResponseDto.builder()
                .message("Остаток лимита успешно восстановлен")
                .build();
    }
}
