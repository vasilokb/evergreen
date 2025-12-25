package aston.lab.orchestratorserver.service.log.impl;

import aston.lab.orchestratorserver.data.constant.ExecutionStatus;
import aston.lab.orchestratorserver.data.model.ExecutionLog;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.data.repository.ExecutionLogRepository;
import aston.lab.orchestratorserver.service.log.ExecutionLogService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ExecutionLogServiceImpl implements ExecutionLogService {

    private final ExecutionLogRepository executionLogRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void executeLoggingForNextStep(
            Saga saga, SagaStep nextSagaStep, Object nextStepRequest) {
        ExecutionLog successLog = ExecutionLog.builder()
                .saga(saga)
                .sagaStep(nextSagaStep)
                .status(ExecutionStatus.NEXT_STEP)
                .build();

        if (nextStepRequest != null) {
            try {
                String jsonResponse = objectMapper.writeValueAsString(nextStepRequest);
                successLog.setRequestBody(jsonResponse);
            } catch (JsonProcessingException e) {
                log.warn("Ошибка сериализации запроса: {}", e.getMessage());
                throw new RuntimeException(e);
            }
        }
        executionLogRepository.save(successLog);
    }

    @Override
    public Object getRequestForThisStep(Saga saga, SagaStep sagaStep, Class<?> dtoClass) {
        ExecutionLog requestLog = executionLogRepository.findFirstBySagaAndSagaStepAndStatus(
                saga, sagaStep, ExecutionStatus.NEXT_STEP);
        Object request;
        try {
            request = objectMapper.readValue(requestLog.getRequestBody(), dtoClass);
        } catch (JsonProcessingException e) {
            log.warn("Ошибка сериализации запроса: {}", e.getMessage());
            throw new RuntimeException(e);
        }
        return request;
    }

    @Override
    public void executeLoggingSuccessStep(Saga saga, SagaStep sagaStep, Object response) {
        ExecutionLog successLog = ExecutionLog.builder()
                .saga(saga)
                .sagaStep(sagaStep)
                .status(ExecutionStatus.SUCCESS)
                .build();

        if (response != null) {
            try {
                String jsonResponse = objectMapper.writeValueAsString(response);
                successLog.setResponseBody(jsonResponse);
            } catch (JsonProcessingException e) {
                log.warn("Ошибка сериализации ответа: {}", e.getMessage());
            }
        }
        executionLogRepository.save(successLog);
    }

    @Transactional
    @Override
    public void executeLoggingStartedStep(Saga saga, SagaStep sagaStep) {
        ExecutionLog requestLog = executionLogRepository.findFirstBySagaAndSagaStepAndStatus(
                saga, sagaStep, ExecutionStatus.NEXT_STEP);
        ExecutionLog successLog = ExecutionLog.builder()
                .saga(saga)
                .sagaStep(sagaStep)
                .status(ExecutionStatus.STARTED)
                .requestBody(requestLog.getRequestBody())
                .build();
        executionLogRepository.save(successLog);
    }

    @Override
    public void executeLoggingCompensatedStep(Saga saga, SagaStep sagaStep, Object response) {
        ExecutionLog successLog = ExecutionLog.builder()
                .saga(saga)
                .sagaStep(sagaStep)
                .status(ExecutionStatus.COMPENSATED)
                .build();

        if (response != null) {
            try {
                String jsonResponse = objectMapper.writeValueAsString(response);
                successLog.setResponseBody(jsonResponse);
            } catch (JsonProcessingException e) {
                log.warn("Ошибка сериализации ответа: {}", e.getMessage());
            }
        }

        executionLogRepository.save(successLog);
    }

    @Override
    public void executeLoggingFailed(Saga saga, SagaStep sagaStep, Exception e) {
        ExecutionLog errorLog = ExecutionLog.builder()
                .saga(saga)
                .sagaStep(sagaStep)
                .status(ExecutionStatus.FAILED)
                .errorMessage(e.getMessage())
                .build();

        log.debug(
                "Ошибка выполнения шага {}, сценарий {}",
                sagaStep.getStepOrder(),
                saga.getScenarioType());
        executionLogRepository.save(errorLog);
    }
}
