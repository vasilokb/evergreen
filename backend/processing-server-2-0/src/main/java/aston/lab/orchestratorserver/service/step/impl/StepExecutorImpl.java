package aston.lab.orchestratorserver.service.step.impl;

import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.service.log.ExecutionLogService;
import aston.lab.orchestratorserver.service.orchestrator.SagaStateService;
import aston.lab.orchestratorserver.service.step.StepExecutor;
import aston.lab.orchestratorserver.service.step.StepFactory;
import aston.lab.orchestratorserver.service.step.StepNavigationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class StepExecutorImpl implements StepExecutor {

    private final StepFactory stepFactory;
    private final ExecutionLogService executionLogService;
    private final SagaStateService sagaStateService;
    private final StepNavigationService stepNavigationService;

    @Override
    public Mono<Void> execute(Saga saga, SagaStep step) {
        LoanRequestIdDto loanRequestIdDto = new LoanRequestIdDto(UUID.fromString(saga.loanRequestId()));

        return executionLogService.executeLoggingStartedStep(saga, step, loanRequestIdDto)
                .then(Mono.defer(() -> stepFactory.getStepService(step)))
                .flatMap(stepService -> stepService.executeStep(step, loanRequestIdDto))
                .flatMap(response -> executionLogService.executeLoggingSuccessStep(saga, step, response))
                .then(sagaStateService.updateSagaSuccess(saga, step))
                .flatMap(updateSaga -> stepNavigationService.getCurrentStep(updateSaga)
                        .flatMap(nextStep -> execute(updateSaga, nextStep)))
                .onErrorResume(e -> {
                            log.error("Step {} failed. Stopping saga.", step.stepOrder(), e);
                            return sagaStateService.updateSagaFailed(saga, step, (Exception) e)
                                    .then(Mono.error(e));
                        });




//                .then(Mono.defer(() -> stepFactory.getStepService(step)
//                                .map(stepService -> stepService.executeStep(step, loanRequestIdDto))
//                ))
//                .flatMap(response -> executionLogService.executeLoggingSuccessStep(saga, step, response)
//                        .then(sagaStateService.updateSagaSuccess(saga, step))
//                )
//                .flatMap(updateSaga ->
//                        stepNavigationService.getCurrentStep(updateSaga)
//                                .flatMap(nextStep -> execute(updateSaga, nextStep))
//                )
//                .onErrorResume(e -> {
//                            log.error("Step {} failed. Stopping saga.", step.stepOrder(), e);
//                            return sagaStateService.updateSagaFailed(saga, step, (Exception) e)
//                                    .then(Mono.error(e));
//                        }
//                );
    }

}
