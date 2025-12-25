// package aston.lab.orchestratorserver.service.orchestrator;
//
// import aston.lab.orchestratorserver.data.constant.Initiator;
// import aston.lab.orchestratorserver.data.constant.SagaStatus;
// import aston.lab.orchestratorserver.data.constant.ScenarioType;
// import aston.lab.orchestratorserver.data.model.Saga;
// import aston.lab.orchestratorserver.data.model.SagaStep;
// import aston.lab.orchestratorserver.data.repository.SagaRepository;
// import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
// import aston.lab.orchestratorserver.dto.PendingSagaResponseDto;
// import aston.lab.orchestratorserver.service.mapper.StartApprovalDtoMapper;
// import aston.lab.orchestratorserver.service.orchestrator.impl.LimitApprovalOrchestratorService;
// import aston.lab.orchestratorserver.service.step.StepExecutor;
// import aston.lab.orchestratorserver.service.step.StepNavigationService;
// import static org.assertj.core.api.Assertions.assertThat;
// import org.junit.jupiter.api.Disabled;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import static org.mockito.ArgumentMatchers.any;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import static org.mockito.Mockito.doAnswer;
// import static org.mockito.Mockito.never;
// import static org.mockito.Mockito.verify;
// import static org.mockito.Mockito.when;
// import org.mockito.junit.jupiter.MockitoExtension;
// import java.time.OffsetDateTime;
// import java.util.List;
// import java.util.UUID;
//
// @Disabled
// @ExtendWith(MockitoExtension.class)
// public class LimitApprovalOrchestratorServiceTest {
//
//    @Mock
//    private SagaRepository sagaRepository;
//
//    @Mock
//    private StepNavigationService stepNavigationService;
//
//    @Mock
//    private StepExecutor stepExecutor;
//
//    @Mock
//    private SagaStateService sagaStateService;
//
//    @Mock
//    private StartApprovalDtoMapper startApprovalDtoMapper;
//
//    @InjectMocks
//    private LimitApprovalOrchestratorService limitApprovalOrchestratorService;
//
//    private static final UUID SAGA_ID = UUID.randomUUID();
//    private static final UUID STEP_ID = UUID.randomUUID();
//    private static final UUID REQUEST_ID = UUID.randomUUID();
//    private static final LoanRequestIdDto REQUEST_ID_DTO = new LoanRequestIdDto(REQUEST_ID);
//
//    @Test
//    void execute_ShouldCreateSagaAndReturnDto() {
//        Saga saga = Saga.builder()
//                .id(SAGA_ID)
//                .loanRequestId(REQUEST_ID.toString())
//                .status(SagaStatus.PENDING)
//                .scenarioType(ScenarioType.LIMIT_APPROVAL)
//                .currentStep(1)
//                .initiator(Initiator.HTTP)
//                .createdAt(OffsetDateTime.now())
//                .build();
//
//        PendingSagaResponseDto responseDto = PendingSagaResponseDto.builder()
//                .sagaId(SAGA_ID)
//                .scenarioType(ScenarioType.LIMIT_APPROVAL.name())
//                .initiator(Initiator.HTTP.name())
//                .status(SagaStatus.PENDING.name())
//                .createdAt(OffsetDateTime.now())
//                .build();
//
//        when(sagaRepository.save(any())).thenReturn(saga);
//        when(startApprovalDtoMapper.toDto(any(Saga.class))).thenReturn(responseDto);
//
//        PendingSagaResponseDto result = limitApprovalOrchestratorService.execute(REQUEST_ID_DTO);
//
//        assertThat(result.getSagaId()).isEqualTo(SAGA_ID);
//        verify(sagaRepository).save(any());
//    }
//
//    @Test
//    void startSagaAsync_ShouldProcessPendingSagas() {
//        Saga saga = Saga.builder()
//                .id(SAGA_ID)
//                .loanRequestId(REQUEST_ID.toString())
//                .status(SagaStatus.PENDING)
//                .scenarioType(ScenarioType.LIMIT_APPROVAL)
//                .currentStep(1)
//                .initiator(Initiator.HTTP)
//                .createdAt(OffsetDateTime.now())
//                .build();
//
//        when(sagaRepository.findByScenarioTypeAndStatusIn(List.of(SagaStatus.PENDING,
// SagaStatus.IN_PROGRESS)))
//                .thenReturn(List.of(saga));
//        when(stepNavigationService.getCurrentStep(saga)).thenReturn(null);
//
//        limitApprovalOrchestratorService.startSagaAsync();
//
//        verify(sagaRepository).findByStatusIn(List.of(SagaStatus.PENDING,
// SagaStatus.IN_PROGRESS));
//        assertThat(saga.getStatus()).isEqualTo(SagaStatus.IN_PROGRESS);
//    }
//
//    @Test
//    void processSaga_ShouldExecuteStepWhenStepExists() {
//        Saga saga = Saga.builder()
//                .id(SAGA_ID)
//                .loanRequestId(REQUEST_ID.toString())
//                .status(SagaStatus.IN_PROGRESS)
//                .scenarioType(ScenarioType.LIMIT_APPROVAL)
//                .currentStep(1)
//                .initiator(Initiator.HTTP)
//                .createdAt(OffsetDateTime.now())
//                .build();
//
//        SagaStep sagaStep = SagaStep.builder()
//                .id(STEP_ID)
//                .stepOrder(1)
//                .build();
//
//        when(stepNavigationService.getCurrentStep(saga)).thenReturn(sagaStep);
//        doAnswer(invocation -> {
//            Saga passedSaga = invocation.getArgument(0);
//            SagaStep passedStep = invocation.getArgument(1);
//            sagaStateService.updateSagaSuccess(passedSaga, passedStep);
//            return null;
//        }).when(stepExecutor).execute(any(), any());
//
//        limitApprovalOrchestratorService.processSaga(saga);
//
//        verify(stepNavigationService).getCurrentStep(saga);
//        verify(stepExecutor).execute(saga, sagaStep);
//        verify(sagaStateService).updateSagaSuccess(saga, sagaStep);
//    }
//
//    @Test
//    void processSaga_ShouldCompleteSagaWhenNoMoreSteps() {
//        Saga saga = Saga.builder()
//                .id(SAGA_ID)
//                .loanRequestId(REQUEST_ID.toString())
//                .status(SagaStatus.IN_PROGRESS)
//                .scenarioType(ScenarioType.LIMIT_APPROVAL)
//                .currentStep(1)
//                .initiator(Initiator.HTTP)
//                .createdAt(OffsetDateTime.now())
//                .build();
//
//        Saga completedSaga = Saga.builder()
//                .status(SagaStatus.COMPLETED)
//                .build();
//
//        when(stepNavigationService.getCurrentStep(saga)).thenReturn(null);
//        when(sagaStateService.completeSaga(saga)).thenReturn(completedSaga);
//
//        limitApprovalOrchestratorService.processSaga(saga);
//
//        verify(stepNavigationService).getCurrentStep(saga);
//        verify(sagaStateService).completeSaga(saga);
//        verify(stepExecutor, never()).execute(any(), any());
//    }
//
// }
