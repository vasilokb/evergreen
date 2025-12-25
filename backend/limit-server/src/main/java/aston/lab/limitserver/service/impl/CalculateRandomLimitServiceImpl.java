package aston.lab.limitserver.service.impl;

import aston.lab.limitserver.data.constant.DecisionStatus;
import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.data.repository.LoanLimitRepository;
import aston.lab.limitserver.dto.ApprovedAmountResponseDto;
import aston.lab.limitserver.dto.ApprovedRateResponseDto;
import aston.lab.limitserver.dto.ApprovedTermMonthsResponseDto;
import aston.lab.limitserver.dto.LoanLimitRemainingAmountResponseDto;
import aston.lab.limitserver.dto.LoanLimitUpdateRemainingAmountRequestDto;
import aston.lab.limitserver.exception.LimitAlreadyExistsException;
import aston.lab.limitserver.exception.LimitNotFoundException;
import aston.lab.limitserver.exception.LoanLimitInsufficientException;
import aston.lab.limitserver.service.CalculateLimitService;
import aston.lab.limitserver.service.StatusService;
import aston.lab.limitserver.service.mapper.LoanLimitDtoMapper;
import java.math.BigDecimal;
import java.math.MathContext;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Transactional
public class CalculateRandomLimitServiceImpl implements CalculateLimitService {

    private final LoanLimitRepository loanLimitRepository;
    private final LoanLimitDtoMapper loanLimitDtoMapper;
    private final StatusService statusService;

    @Override
    public ApprovedAmountResponseDto calculateLimit(UUID loanRequestId) {

        if (loanLimitRepository.findByLoanRequestId(loanRequestId).isPresent()) {
            throw new LimitAlreadyExistsException("Лимит уже существует");
        }

        final long MINIMUM_LIMIT = 1000000;
        final long REJECTED_LIMIT = 3000000;
        final long APPROVED_LIMIT = 10000000;
        final long MAXIMUM_LIMIT = 100000000;

        BigDecimal limit = BigDecimal.valueOf(
                        MINIMUM_LIMIT + (long) (Math.random() * (MAXIMUM_LIMIT - MINIMUM_LIMIT)))
                .round(new MathContext(3));

        DecisionStatus decisionStatus;
        if (limit.compareTo(BigDecimal.valueOf(REJECTED_LIMIT)) < 0) {
            decisionStatus = DecisionStatus.REJECTED;
        } else if (limit.compareTo(BigDecimal.valueOf(APPROVED_LIMIT)) < 0) {
            decisionStatus = DecisionStatus.PRE_APPROVED;
        } else {
            decisionStatus = DecisionStatus.APPROVED;
        }
        LoanLimit loanLimit = LoanLimit.builder()
                .approvedAmount(limit)
                .remainingAmount(limit)
                .decisionDate(OffsetDateTime.now())
                .loanRequestId(loanRequestId)
                .decisionStatus(decisionStatus)
                .managerId(UUID.randomUUID()) // TODO ID менеджера должно приходить с запросом.
                // Пока здесь
                // заглушка для БД.
                .build();

        statusService.updateStatus(loanLimit);
        return loanLimitDtoMapper.toApprovedAmountResponseDto(loanLimitRepository.save(loanLimit));
    }

    @Override
    public ApprovedTermMonthsResponseDto calculateTermMonth(UUID loanRequestId) {

        LoanLimit loanLimit = loanLimitRepository
                .findByLoanRequestId(loanRequestId)
                .orElseThrow(() -> new LimitNotFoundException("Лимит не найден"));

        if (loanLimit.getApprovedTermMonths() == 0) {
            int approvedTermMonth = 12 * (int) (Math.random() * 9 + 1);
            loanLimit.setApprovedTermMonths(approvedTermMonth);
            loanLimitRepository.save(loanLimit);
            return new ApprovedTermMonthsResponseDto(approvedTermMonth);
        } else {
            return new ApprovedTermMonthsResponseDto(loanLimit.getApprovedTermMonths());
        }
    }

    @Override
    public ApprovedRateResponseDto calculateRate(UUID loanRequestId) {
        int from = 5;
        int to = 18;
        int rate = ThreadLocalRandom.current().nextInt(from, to + 1);
        LoanLimit limit = loanLimitRepository
                .findByLoanRequestId(loanRequestId)
                .orElseThrow(() -> new LimitNotFoundException("Лимит не найден"));
        limit.setApprovedRate(BigDecimal.valueOf(rate));
        loanLimitRepository.save(limit);

        return new ApprovedRateResponseDto()
                .toBuilder().loanRequestId(loanRequestId).approvedRate(rate).build();
    }

    @Override
    public LoanLimitRemainingAmountResponseDto calculateAmountSubRequest(
            LoanLimitUpdateRemainingAmountRequestDto loanLimitForUpdateRemainingAmountRequestDto) {
        LoanLimit loanLimit = loanLimitRepository
                .findByLoanRequestId(loanLimitForUpdateRemainingAmountRequestDto.getLoanRequestId())
                .orElseThrow(() -> new LimitNotFoundException(
                        "Сервер не может найти данные согласно запросу"));

        BigDecimal subRequestAmount = BigDecimal.valueOf(
                loanLimitForUpdateRemainingAmountRequestDto.getSubRequestAmount());
        if (loanLimit.getRemainingAmount().compareTo(subRequestAmount) < 0) {
            throw new LoanLimitInsufficientException(
                    "Запрашиваемая сумма превышает остаток по лимиту");
        }
        BigDecimal newRemainingAmount = loanLimit.getRemainingAmount().subtract(subRequestAmount);
        loanLimit.setRemainingAmount(newRemainingAmount);
        loanLimitRepository.save(loanLimit);
        return new LoanLimitRemainingAmountResponseDto(
                loanLimit.getLoanRequestId(), loanLimit.getRemainingAmount().intValue());
    }
}
