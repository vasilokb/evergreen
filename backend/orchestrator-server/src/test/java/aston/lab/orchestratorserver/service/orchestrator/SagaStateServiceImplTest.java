// package aston.lab.orchestratorserver.service.orchestrator;
//
// import aston.lab.orchestratorserver.data.constant.SagaStatus;
// import aston.lab.orchestratorserver.data.constant.ScenarioType;
// import aston.lab.orchestratorserver.data.model.Saga;
// import aston.lab.orchestratorserver.data.model.SagaStep;
// import aston.lab.orchestratorserver.data.repository.SagaRepository;
// import aston.lab.orchestratorserver.service.log.ExecutionLogService;
// import aston.lab.orchestratorserver.service.orchestrator.impl.SagaStateServiceImpl;
// import aston.lab.orchestratorserver.service.step.StepNavigationService;
// import static org.assertj.core.api.Assertions.assertThat;
// import org.junit.jupiter.api.Disabled;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import static org.mockito.Mockito.verify;
// import static org.mockito.Mockito.when;
// import org.mockito.junit.jupiter.MockitoExtension;
//
// @Disabled
// @ExtendWith(MockitoExtension.class)
// public class SagaStateServiceImplTest {
//
//    @Mock
//    private ExecutionLogService executionLogService;
//
//    @Mock
//    private SagaRepository sagaRepository;
//
//    @Mock
//    private StepNavigationService stepNavigationService;
//
//    @InjectMocks
//    private SagaStateServiceImpl sagaStateService;
//
//    private static final Saga SAGA = Saga.builder()
//            .currentStep(1)
//            .scenarioType(ScenarioType.LIMIT_APPROVAL)
//            .status(SagaStatus.IN_PROGRESS)
//            .build();
//
//    private static final SagaStep SAGA_STEP = SagaStep.builder()
//            .stepOrder(1)
//            .build();
//
//    @Test
//    void updateSagaSuccess_ShouldMoveToNextStepWhenNotLast() {
//        when(stepNavigationService.isLastStep(SAGA, SAGA_STEP)).thenReturn(false);
//
//        sagaStateService.updateSagaSuccess(SAGA, SAGA_STEP);
//
//        assertThat(SAGA.getCurrentStep()).isEqualTo(2);
//        assertThat(SAGA.getStatus()).isEqualTo(SagaStatus.IN_PROGRESS);
//        verify(sagaRepository).save(SAGA);
//        verify(stepNavigationService).isLastStep(SAGA, SAGA_STEP);
//    }
//
//    @Test
//    void updateSagaSuccess_ShouldCompleteSagaWhenLastStep() {
//        when(stepNavigationService.isLastStep(SAGA, SAGA_STEP)).thenReturn(true);
//
//        sagaStateService.updateSagaSuccess(SAGA, SAGA_STEP);
//
//        assertThat(SAGA.getStatus()).isEqualTo(SagaStatus.COMPLETED);
//        verify(sagaRepository).save(SAGA);
//        verify(stepNavigationService).isLastStep(SAGA, SAGA_STEP);
//    }
//
//    @Test
//    void updateSagaFailed_ShouldMarkSagaAsFailedAndLogError() {
//        Exception exception = new RuntimeException("Test error");
//
//        sagaStateService.updateSagaFailed(SAGA, SAGA_STEP, exception);
//
//        assertThat(SAGA.getStatus()).isEqualTo(SagaStatus.FAILED);
//        verify(sagaRepository).save(SAGA);
//        verify(executionLogService).executeLoggingFailed(SAGA, SAGA_STEP, exception);
//    }
//
//    @Test
//    void completedSaga_ShouldMarkSagaAsCompleted() {
//        sagaStateService.completeSaga(SAGA);
//
//        assertThat(SAGA.getStatus()).isEqualTo(SagaStatus.COMPLETED);
//        verify(sagaRepository).save(SAGA);
//    }
//
//    @Test
//    void moveToNextStep_ShouldIncrementCurrentStep() {
//        sagaStateService.updateSagaSuccess(SAGA, SAGA_STEP);
//
//        assertThat(SAGA.getCurrentStep()).isEqualTo(2);
//        verify(sagaRepository).save(SAGA);
//    }
//
//    @Test
//    void updateSagaSuccess_ShouldHandleSingleStepScenario() {
//        when(stepNavigationService.isLastStep(SAGA, SAGA_STEP)).thenReturn(true);
//
//        sagaStateService.updateSagaSuccess(SAGA, SAGA_STEP);
//
//        assertThat(SAGA.getStatus()).isEqualTo(SagaStatus.COMPLETED);
//        verify(sagaRepository).save(SAGA);
//        verify(stepNavigationService).isLastStep(SAGA, SAGA_STEP);
//    }
//
// }
