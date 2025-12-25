package aston.lab.limitserver.service.impl;

import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.data.repository.LoanLimitRepository;
import aston.lab.limitserver.dto.DecisionStatusRequestDto;
import aston.lab.limitserver.dto.DecisionStatusResponseDto;
import aston.lab.limitserver.dto.EnrichStatusRequestDto;
import aston.lab.limitserver.dto.LimitInfoResponseDto;
import aston.lab.limitserver.dto.LimitSpecificInfoResponseDto;
import aston.lab.limitserver.dto.LoanRequestApprovedStatusResponseDto;
import aston.lab.limitserver.dto.LoanRequestIdsDto;
import aston.lab.limitserver.exception.LimitNotFoundException;
import aston.lab.limitserver.integration.kafka.producer.LoanRequestStatusProducerService;
import aston.lab.limitserver.integration.orchestrator.dto.response.EnrichLoanRequestResponseDto;
import aston.lab.limitserver.integration.orchestrator.feign.OrchestratorFeignClient;
import aston.lab.limitserver.service.LimitServerService;
import aston.lab.limitserver.service.StatusService;
import aston.lab.limitserver.service.mapper.LoanLimitDtoMapper;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class LimitServerServiceImpl implements LimitServerService {

    private final LoanLimitRepository loanLimitRepository;
    private final LoanLimitDtoMapper loanLimitDtoMapper;
    private final LoanRequestStatusProducerService loanRequestStatusProducerService;
    private final StatusService statusService;
    private final MessageSource messageSource;
    private final OrchestratorFeignClient orchestratorFeignClient;

    @Override
    public List<LimitInfoResponseDto> getLimitInfoByLoanRequestId(
            LoanRequestIdsDto loanRequestIds) {
        return loanLimitRepository
                .findAllByLoanRequestIdIn(loanRequestIds.getLoanRequestId())
                .stream()
                .map(loanLimitDtoMapper::toLimitInfoResponseDto)
                .toList();
    }

    @Override
    public DecisionStatusResponseDto changeStatus(
            DecisionStatusRequestDto decisionStatusRequestDto) {
        LoanLimit loanLimit = loanLimitRepository
                .findByLoanRequestId(decisionStatusRequestDto.getLoanRequestId())
                .orElseThrow(() -> new LimitNotFoundException("Данные не найдены."));
        loanLimit.setDecisionStatus(decisionStatusRequestDto.getDecisionStatus());

        loanLimitRepository.save(loanLimit);
        statusService.updateStatus(loanLimit);
        return DecisionStatusResponseDto.builder()
                .decisionStatus(loanLimit.getDecisionStatus().toString())
                .message("Статус лимита успешно изменен")
                .build();
    }

    @Override
    public LoanRequestApprovedStatusResponseDto enrichStatus(
            EnrichStatusRequestDto enrichStatusRequestDto) {
        UUID requestId = enrichStatusRequestDto.getLoanRequestId();
        loanRequestStatusProducerService.sendLoanRequestApprovedStatus(enrichStatusRequestDto);

        List<EnrichLoanRequestResponseDto> enrichedData =
                orchestratorFeignClient.enrichLoanRequest(List.of(requestId));

        EnrichLoanRequestResponseDto enriched = enrichedData.stream()
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException(
                        "Не удалось получить данные от оркестратора для формирования ответа"));

        LoanLimit loanLimit = loanLimitRepository
                .findByLoanRequestId(requestId)
                .orElseThrow(() -> new LimitNotFoundException("Данные не найдены."));

        return loanLimitDtoMapper.toLoanRequestApprovedStatusResponseDto(enriched, loanLimit);
    }

    @Override
    public LimitSpecificInfoResponseDto getLimitInfo(UUID limitId) {
        LoanLimit loanLimit = loanLimitRepository
                .findById(limitId)
                .orElseThrow(() -> new EntityNotFoundException(messageSource.getMessage(
                        "limit.not.found", new Object[] {limitId}, Locale.getDefault())));
        return loanLimitDtoMapper.toLimitSpecificInfoResponseDto(loanLimit);
    }
}
