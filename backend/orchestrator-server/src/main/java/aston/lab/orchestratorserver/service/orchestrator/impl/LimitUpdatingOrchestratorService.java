package aston.lab.orchestratorserver.service.orchestrator.impl;

import aston.lab.orchestratorserver.data.constant.Initiator;
import aston.lab.orchestratorserver.data.constant.SagaStatus;
import aston.lab.orchestratorserver.data.constant.ScenarioType;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.data.repository.SagaRepository;
import aston.lab.orchestratorserver.dto.LimitUpdateRequestDto;
import aston.lab.orchestratorserver.dto.PendingSagaResponseDto;
import aston.lab.orchestratorserver.service.log.ExecutionLogService;
import aston.lab.orchestratorserver.service.mapper.StartApprovalDtoMapper;
import aston.lab.orchestratorserver.service.orchestrator.OrchestratorService;
import aston.lab.orchestratorserver.service.step.StepNavigationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
@Qualifier("limitUpdatingOrchestratorService")
public class LimitUpdatingOrchestratorService
        implements OrchestratorService<LimitUpdateRequestDto> {

    private final SagaRepository sagaRepository;
    private final StepNavigationService stepNavigationService;
    private final StartApprovalDtoMapper startApprovalDtoMapper;
    private final ExecutionLogService executionLogService;

    @Override
    public PendingSagaResponseDto execute(LimitUpdateRequestDto limitUpdateRequestDto) {
        Saga saga = Saga.builder()
                .loanRequestId(limitUpdateRequestDto.getRequestId().toString())
                .scenarioType(ScenarioType.LIMIT_UPDATING)
                .status(SagaStatus.PENDING)
                .currentStep(1)
                .initiator(Initiator.HTTP)
                .build();

        sagaRepository.save(saga);
        SagaStep currentStep = stepNavigationService.getCurrentStep(saga);
        executionLogService.executeLoggingForNextStep(saga, currentStep, limitUpdateRequestDto);
        log.debug("Saga id={} initialized with scenario={}", saga.getId(), saga.getScenarioType());
        return startApprovalDtoMapper.toDto(saga);
    }
}
