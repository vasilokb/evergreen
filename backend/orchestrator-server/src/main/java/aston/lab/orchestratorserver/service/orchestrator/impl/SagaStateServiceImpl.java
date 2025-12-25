package aston.lab.orchestratorserver.service.orchestrator.impl;

import aston.lab.orchestratorserver.data.constant.SagaStatus;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.data.repository.SagaRepository;
import aston.lab.orchestratorserver.service.orchestrator.SagaStateService;
import aston.lab.orchestratorserver.service.step.StepNavigationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SagaStateServiceImpl implements SagaStateService {

    private final SagaRepository sagaRepository;
    private final StepNavigationService stepNavigationService;

    @Override
    @Transactional
    public Saga updateSagaSuccess(Saga saga, SagaStep step) {
        SagaStatus currentStatus = saga.getStatus();
        if (currentStatus == SagaStatus.ROLLBACK
                || currentStatus == SagaStatus.FAILED
                || currentStatus == SagaStatus.COMPLETED) {
            return saga;
        }

        if (stepNavigationService.isLastStep(saga, step)) {
            return completeSaga(saga);
        } else {
            return moveToNextStep(saga, step);
        }
    }

    @Override
    public Saga compensateSagaSuccess(Saga saga, SagaStep step) {
        if (stepNavigationService.hasMoreSteps(saga, step)) {
            return updateSagaToFailed(saga);
        } else {
            return moveToPreviousStep(saga, step);
        }
    }

    @Override
    public Saga completeSaga(Saga saga) {
        saga.setStatus(SagaStatus.COMPLETED);
        log.debug("Saga id={} completed", saga.getId());
        return sagaRepository.save(saga);
    }

    private Saga moveToNextStep(Saga saga, SagaStep currentStep) {
        saga.setCurrentStep(currentStep.getStepOrder() + 1);
        return sagaRepository.save(saga);
    }

    private Saga moveToPreviousStep(Saga saga, SagaStep currentStep) {
        saga.setCurrentStep(currentStep.getStepOrder() - 1);
        return sagaRepository.save(saga);
    }

    @Override
    public void updateSagaToRollback(Saga saga, SagaStep sagaStep) {
        if (saga.getStatus() != SagaStatus.ROLLBACK) {
            log.debug(
                    "Saga id={} failed at step {}. Saga to ROLLBACK state.",
                    saga.getId(),
                    sagaStep.getStepOrder());
            saga.setStatus(SagaStatus.ROLLBACK);
            sagaRepository.save(saga);
        }
    }

    @Override
    public Saga updateSagaToFailed(Saga saga) {
        log.debug("Saga id={} failed.", saga.getId());
        saga.setStatus(SagaStatus.FAILED);
        return sagaRepository.save(saga);
    }
}
