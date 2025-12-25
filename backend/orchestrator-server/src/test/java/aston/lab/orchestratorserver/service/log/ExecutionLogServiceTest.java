// package aston.lab.orchestratorserver.service.log;
//
// import aston.lab.orchestratorserver.data.constant.ExecutionStatus;
// import aston.lab.orchestratorserver.data.model.ExecutionLog;
// import aston.lab.orchestratorserver.data.model.Saga;
// import aston.lab.orchestratorserver.data.model.SagaStep;
// import aston.lab.orchestratorserver.data.repository.ExecutionLogRepository;
// import aston.lab.orchestratorserver.service.log.impl.ExecutionLogServiceImpl;
// import com.fasterxml.jackson.core.JsonProcessingException;
// import com.fasterxml.jackson.databind.ObjectMapper;
// import static org.assertj.core.api.Assertions.assertThat;
// import org.junit.jupiter.api.Disabled;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.ArgumentCaptor;
// import static org.mockito.ArgumentMatchers.any;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import static org.mockito.Mockito.verify;
// import static org.mockito.Mockito.when;
// import org.mockito.junit.jupiter.MockitoExtension;
// import java.util.UUID;
//
// @Disabled
// @ExtendWith(MockitoExtension.class)
// public class ExecutionLogServiceTest {
//
//    @Mock
//    private ExecutionLogRepository executionLogRepository;
//
//    @Mock
//    private ObjectMapper objectMapper;
//
//    @InjectMocks
//    private ExecutionLogServiceImpl executionLogService;
//
//    private final Saga saga = Saga.builder()
//            .id(UUID.randomUUID())
//            .build();
//
//    private final SagaStep sagaStep = SagaStep.builder()
//            .id(UUID.randomUUID())
//            .build();
//
//    @Test
//    void executeLoggingSuccessStep_ShouldSaveSuccessLogWithResponse() throws
// JsonProcessingException {
//        Object response = new Object();
//        String jsonResponse = "{\"status\":\"OK\"}";
//        when(objectMapper.writeValueAsString(response)).thenReturn(jsonResponse);
//
//        ArgumentCaptor<ExecutionLog> logCaptor = ArgumentCaptor.forClass(ExecutionLog.class);
//        executionLogService.executeLoggingSuccessStep(saga, sagaStep, response);
//        verify(executionLogRepository).save(logCaptor.capture());
//
//        ExecutionLog executionLog = logCaptor.getValue();
//        assertThat(executionLog.getSaga()).isEqualTo(saga);
//        assertThat(executionLog.getSagaStep()).isEqualTo(sagaStep);
//        assertThat(executionLog.getStatus()).isEqualTo(ExecutionStatus.SUCCESS);
//        assertThat(executionLog.getResponseBody()).isEqualTo(jsonResponse);
//        assertThat(executionLog.getErrorMessage()).isEqualTo(null);
//    }
//
//    @Test
//    void executeLoggingSuccessStep_ShouldHandleJsonProcessingException() throws
// JsonProcessingException {
//        Object response = new Object();
//        when(objectMapper.writeValueAsString(response))
//                .thenThrow(new JsonProcessingException("Serialization error") {
//                });
//
//        executionLogService.executeLoggingSuccessStep(saga, sagaStep, response);
//
//        verify(executionLogRepository).save(any(ExecutionLog.class));
//    }
//
//    @Test
//    void executeLoggingSuccessStep_ShouldSaveSuccessLogWithoutResponse() {
//        executionLogService.executeLoggingSuccessStep(saga, sagaStep, null);
//
//        ArgumentCaptor<ExecutionLog> logCaptor = ArgumentCaptor.forClass(ExecutionLog.class);
//        verify(executionLogRepository).save(logCaptor.capture());
//
//        ExecutionLog savedLog = logCaptor.getValue();
//        assertThat(savedLog.getResponseBody()).isNull();
//    }
//
//    @Test
//    void executeLoggingError_ShouldSaveFailedLog() {
//        Exception exception = new RuntimeException("Test error");
//
//        executionLogService.executeLoggingFailed(saga, sagaStep, exception);
//
//        ArgumentCaptor<ExecutionLog> logCaptor = ArgumentCaptor.forClass(ExecutionLog.class);
//        verify(executionLogRepository).save(logCaptor.capture());
//
//        ExecutionLog savedLog = logCaptor.getValue();
//        assertThat(savedLog.getSaga()).isEqualTo(saga);
//        assertThat(savedLog.getSagaStep()).isEqualTo(sagaStep);
//        assertThat(savedLog.getStatus()).isEqualTo(ExecutionStatus.FAILED);
//        assertThat(savedLog.getErrorMessage()).isEqualTo("Test error");
//        assertThat(savedLog.getResponseBody()).isNull();
//    }
//
//    @Test
//    void executeLoggingFailed_ShouldHandleNullException() {
//        Exception ex = new RuntimeException("Error message");
//        executionLogService.executeLoggingFailed(saga, sagaStep, ex);
//
//        ArgumentCaptor<ExecutionLog> logCaptor = ArgumentCaptor.forClass(ExecutionLog.class);
//        verify(executionLogRepository).save(logCaptor.capture());
//
//        ExecutionLog savedLog = logCaptor.getValue();
//        assertThat(savedLog.getErrorMessage()).isEqualTo("Error message");
//    }
//
// }
