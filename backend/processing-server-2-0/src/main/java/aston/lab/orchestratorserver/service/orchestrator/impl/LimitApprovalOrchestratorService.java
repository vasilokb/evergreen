package aston.lab.orchestratorserver.service.orchestrator.impl;

import aston.lab.orchestratorserver.data.constant.Initiator;
import aston.lab.orchestratorserver.data.constant.SagaStatus;
import aston.lab.orchestratorserver.data.constant.ScenarioType;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.repository.SagaRepository;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.PendingSagaResponseDto;
import aston.lab.orchestratorserver.service.mapper.StartApprovalDtoMapper;
import aston.lab.orchestratorserver.service.orchestrator.OrchestratorService;
import aston.lab.orchestratorserver.service.step.StepExecutor;
import aston.lab.orchestratorserver.service.step.StepNavigationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import java.time.OffsetDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class LimitApprovalOrchestratorService implements OrchestratorService {

    private final SagaRepository sagaRepository;
    private final StepNavigationService stepNavigationService;
    private final StepExecutor stepExecutor;
    private final StartApprovalDtoMapper startApprovalDtoMapper;

    @Override
    public Mono<PendingSagaResponseDto> execute(LoanRequestIdDto loanRequestIdDto) {
        Saga saga = new Saga(
                null,
                loanRequestIdDto.getLoanRequestId().toString(),
                ScenarioType.LIMIT_APPROVAL,
                1,
                SagaStatus.PENDING,
                Initiator.HTTP,
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );
        return sagaRepository.save(saga)
                .flatMap(saved -> {
                    log.debug("Saga id={} initialized", saved.id());
                    return processSaga(saved)
                            .subscribeOn(Schedulers.boundedElastic())
                            .doOnError(e -> log.error("Saga id={} failed to start: {}", saved.id(), e.getMessage()))
                            .onErrorResume(e -> Mono.empty())
                            .thenReturn(startApprovalDtoMapper.toDto(saved));
                });
    }

    private Mono<Void> processSaga(Saga saga) {
        Saga updatedSaga = new Saga(
                saga.id(),
                saga.loanRequestId(),
                saga.scenarioType(),
                saga.currentStep(),
                SagaStatus.IN_PROGRESS,
                saga.initiator(),
                saga.createdAt(),
                OffsetDateTime.now()
        );


        return sagaRepository.save(updatedSaga)
                .flatMap(saved -> stepNavigationService.getCurrentStep(saved)
                        .flatMap(currentStep ->
                                stepExecutor.execute(updatedSaga, currentStep)
                        ))
                .doOnSuccess(__ -> log.info("Saga id={} fully processed", updatedSaga.id()))
                .doOnError(e -> log.error("Saga id={} failed: {}", saga.id(), e.getMessage(), e));
    }

}
