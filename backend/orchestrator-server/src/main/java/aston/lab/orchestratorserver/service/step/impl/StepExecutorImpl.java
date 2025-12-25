package aston.lab.orchestratorserver.service.step.impl;

import aston.lab.orchestratorserver.data.constant.SagaStatus;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.service.log.ExecutionLogService;
import aston.lab.orchestratorserver.service.orchestrator.SagaStateService;
import aston.lab.orchestratorserver.service.step.StepExecutor;
import aston.lab.orchestratorserver.service.step.StepFactory;
import aston.lab.orchestratorserver.service.step.StepNavigationService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class StepExecutorImpl implements StepExecutor {

    private final StepFactory stepFactory;
    private final ExecutionLogService executionLogService;
    private final SagaStateService sagaStateService;
    private final StepNavigationService stepNavigationService;

    @Async
    @Override
    public void execute(Saga saga, SagaStep step) {
        try {
            executionLogService.executeLoggingStartedStep(saga, step);
            Object response = stepFactory.getStepService(step).executeStep(saga, step);
            executionLogService.executeLoggingSuccessStep(saga, step, response);
            saga = sagaStateService.updateSagaSuccess(saga, step);
            if (saga.getStatus() != SagaStatus.COMPLETED) {
                SagaStep nextStep = stepNavigationService.getCurrentStep(saga);
                execute(saga, nextStep);
            }
        } catch (Exception e) {
            executionLogService.executeLoggingFailed(saga, step, e);
            SagaStep currentStep = stepNavigationService.getCurrentStep(saga);
            sagaStateService.updateSagaToRollback(saga, step);
            compensationExecute(saga, currentStep);
        }
    }

    @Override
    public void compensationExecute(Saga saga, SagaStep step) {
        try {
            if (step == null) {
                sagaStateService.updateSagaToFailed(saga);
            } else {
                Object response = stepFactory.getStepService(step).compensateExecute(saga, step);
                executionLogService.executeLoggingCompensatedStep(saga, step, response);
                saga = sagaStateService.compensateSagaSuccess(saga, step);
                if (saga.getStatus() != SagaStatus.FAILED) {
                    SagaStep currentStep = stepNavigationService.getCurrentStep(saga);
                    compensationExecute(saga, currentStep);
                }
            }
        } catch (Exception e) {
            log.error("Ошибка компенсации: шаг {}", step.getStepOrder(), e);
        }
    }
}
