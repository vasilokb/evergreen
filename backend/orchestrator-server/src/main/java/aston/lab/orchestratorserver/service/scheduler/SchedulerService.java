package aston.lab.orchestratorserver.service.scheduler;

import aston.lab.orchestratorserver.data.constant.SagaStatus;
import aston.lab.orchestratorserver.data.constant.ScenarioType;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.data.repository.SagaRepository;
import aston.lab.orchestratorserver.service.orchestrator.SagaStateService;
import aston.lab.orchestratorserver.service.step.StepExecutor;
import aston.lab.orchestratorserver.service.step.StepNavigationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SchedulerService {

    private final SagaRepository sagaRepository;
    private final StepNavigationService stepNavigationService;
    private final StepExecutor stepExecutor;
    private final SagaStateService sagaStateService;

    @Scheduled(fixedDelay = 5000, scheduler = "limitUpdatingScheduler")
    @Transactional
    public void startLimitUpdatingSagaAsync() {
        List<Saga> pendingSagas = sagaRepository.findByScenarioTypeAndStatusIn(
                ScenarioType.LIMIT_UPDATING, List.of(SagaStatus.PENDING, SagaStatus.IN_PROGRESS));
        for (Saga saga : pendingSagas) {
            processSaga(saga);
        }
    }

    @Scheduled(fixedDelay = 5000, scheduler = "limitApprovalScheduler")
    @Transactional
    public void startLimitApprovalSagaAsync() {
        List<Saga> pendingSagas = sagaRepository.findByScenarioTypeAndStatusIn(
                ScenarioType.LIMIT_APPROVAL, List.of(SagaStatus.PENDING, SagaStatus.IN_PROGRESS));

        for (Saga saga : pendingSagas) {
            processSaga(saga);
        }
    }

    public void processSaga(Saga saga) {
        log.debug("Saga id={} start process", saga.getId());
        if (saga.getStatus().equals(SagaStatus.PENDING)) {
            saga.setStatus(SagaStatus.IN_PROGRESS);
            sagaRepository.saveAndFlush(saga);
        }

        SagaStep currentStep = stepNavigationService.getCurrentStep(saga);
        if (currentStep != null) {
            stepExecutor.execute(saga, currentStep);
        } else {
            sagaStateService.completeSaga(saga);
        }
    }
}
