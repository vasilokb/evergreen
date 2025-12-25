package aston.lab.orchestratorserver.service.orchestrator.impl;

import aston.lab.orchestratorserver.data.constant.SagaStatus;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.data.repository.SagaRepository;
import aston.lab.orchestratorserver.service.log.ExecutionLogService;
import aston.lab.orchestratorserver.service.orchestrator.SagaStateService;
import aston.lab.orchestratorserver.service.step.StepNavigationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.time.OffsetDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class SagaStateServiceImpl implements SagaStateService {

    private final ExecutionLogService executionLogService;
    private final SagaRepository sagaRepository;
    private final StepNavigationService stepNavigationService;

    @Override
    public Mono<Saga> updateSagaSuccess(Saga saga, SagaStep step) {
        return stepNavigationService.isLastStep(saga, step)
                .flatMap(isLast -> {
                    if (isLast) {
                        return completeSaga(saga);
                    } else {
                        return moveToNextStep(saga, step);
                    }
                });
    }

    @Override
    public Mono<Saga> completeSaga(Saga saga) {
        Saga newSaga = new Saga(
                saga.id(),
                saga.loanRequestId(),
                saga.scenarioType(),
                saga.currentStep(),
                SagaStatus.COMPLETED,
                saga.initiator(),
                saga.createdAt(),
                OffsetDateTime.now());
        return sagaRepository.save(newSaga)
                .doOnSuccess(saved -> log.info("Saga id={} completed", saved.id()));
    }

    private Mono<Saga> moveToNextStep(Saga saga, SagaStep currentStep) {
        Saga newSaga = new Saga(
                saga.id(),
                saga.loanRequestId(),
                saga.scenarioType(),
                currentStep.stepOrder() + 1,
                saga.status(),
                saga.initiator(),
                saga.createdAt(),
                OffsetDateTime.now());
        return sagaRepository.save(newSaga);
    }

    @Override
    public Mono<Void> updateSagaFailed(Saga saga, SagaStep step, Exception e) {
        Saga newSaga = new Saga(
                saga.id(),
                saga.loanRequestId(),
                saga.scenarioType(),
                saga.currentStep(),
                SagaStatus.FAILED,
                saga.initiator(),
                saga.createdAt(),
                OffsetDateTime.now());
        return executionLogService.executeLoggingFailed(saga, step, e)
                .then(sagaRepository.save(newSaga))
                .doOnNext(saved -> log.warn("Saga step {} failed. Rolling back", step.stepOrder()))
                .then();
    }

}
