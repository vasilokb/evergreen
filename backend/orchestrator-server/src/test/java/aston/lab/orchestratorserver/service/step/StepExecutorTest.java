// package aston.lab.orchestratorserver.service.step;
//
// import aston.lab.orchestratorserver.data.constant.Initiator;
// import aston.lab.orchestratorserver.data.constant.SagaStatus;
// import aston.lab.orchestratorserver.data.constant.ScenarioType;
// import aston.lab.orchestratorserver.data.model.Saga;
// import aston.lab.orchestratorserver.data.model.SagaStep;
// import aston.lab.orchestratorserver.service.log.ExecutionLogService;
// import aston.lab.orchestratorserver.service.orchestrator.SagaStateService;
// import aston.lab.orchestratorserver.service.step.impl.StepExecutorImpl;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Disabled;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import static org.mockito.ArgumentMatchers.any;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import static org.mockito.Mockito.never;
// import static org.mockito.Mockito.verify;
// import static org.mockito.Mockito.when;
// import org.mockito.junit.jupiter.MockitoExtension;
// import java.time.OffsetDateTime;
// import java.util.UUID;
//
// @Disabled
// @ExtendWith(MockitoExtension.class)
// public class StepExecutorTest {
//
//    @Mock
//    private StepFactory stepFactory;
//
//    @Mock
//    private ExecutionLogService executionLogService;
//
//    @Mock
//    private SagaStateService sagaStateService;
//
//    @Mock
//    private StepService stepService;
//
//    @InjectMocks
//    private StepExecutorImpl stepExecutor;
//
//    private Saga saga;
//    private SagaStep step;
//
//    @BeforeEach
//    void setUp() {
//        saga = Saga.builder()
//                .id(UUID.randomUUID())
//                .loanRequestId(UUID.randomUUID().toString())
//                .status(SagaStatus.PENDING)
//                .scenarioType(ScenarioType.LIMIT_APPROVAL)
//                .currentStep(1)
//                .initiator(Initiator.HTTP)
//                .createdAt(OffsetDateTime.now())
//                .build();
//
//        step = SagaStep.builder()
//                .id(UUID.randomUUID())
//                .stepOrder(1)
//                .build();
//    }
//
//    @Test
//    void execute_ShouldCompleteSuccessfully() {
//        Object response = new Object();
//
//        when(stepFactory.getStepService(step)).thenReturn(stepService);
//        when(stepService.executeStep(any(), any())).thenReturn(response);
//
//        stepExecutor.execute(saga, step);
//
//        verify(executionLogService).executeLoggingSuccessStep(saga, step, response);
//        verify(sagaStateService).updateSagaSuccess(saga, step);
//    }
//
//    @Test
//    void execute_ShouldHandleFailure() {
//        RuntimeException exception = new RuntimeException("Error");
//
//        when(stepFactory.getStepService(step)).thenReturn(stepService);
//        when(stepService.executeStep(any(), any())).thenThrow(exception);
//
//        stepExecutor.execute(saga, step);
//
//        verify(sagaStateService).updateSagaFailed(saga, step, exception);
//        verify(executionLogService, never()).executeLoggingSuccessStep(any(), any(), any());
//    }
//
// }
