package aston.lab.orchestratorserver.service.log.impl;

import aston.lab.orchestratorserver.data.constant.ExecutionStatus;
import aston.lab.orchestratorserver.data.model.ExecutionLog;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.data.repository.ExecutionLogRepository;
import aston.lab.orchestratorserver.service.log.ExecutionLogFactory;
import aston.lab.orchestratorserver.service.log.ExecutionLogService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@Slf4j
@RequiredArgsConstructor
public class ExecutionLogServiceImpl implements ExecutionLogService {

    private final ExecutionLogRepository executionLogRepository;
    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> executeLoggingSuccessStep(Saga saga, SagaStep sagaStep, Object response) {
        return serialize(response)
                .flatMap(responseBody -> {
                    ExecutionLog executionLog = ExecutionLogFactory.of(
                            saga,
                            sagaStep,
                            ExecutionStatus.SUCCESS,
                            null,
                            responseBody,
                            null
                    );
                    return executionLogRepository.save(executionLog);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    ExecutionLog executionLog = ExecutionLogFactory.of(
                            saga,
                            sagaStep,
                            ExecutionStatus.SUCCESS,
                            null,
                            null,
                            null
                    );
                    return executionLogRepository.save(executionLog);
                }))
                .doOnSuccess(executionLog -> log.info("Saving success log: {}", executionLog))
                .then();
    }

    @Override
    public Mono<Void> executeLoggingStartedStep(Saga saga, SagaStep sagaStep, Object request) {
        return serialize(request)
                .flatMap(requestBody -> {
                    ExecutionLog executionLog = ExecutionLogFactory.of(
                            saga,
                            sagaStep,
                            ExecutionStatus.STARTED,
                            requestBody,
                            null,
                            null
                    );
                    return executionLogRepository.save(executionLog);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    ExecutionLog executionLog = ExecutionLogFactory.of(
                            saga,
                            sagaStep,
                            ExecutionStatus.STARTED,
                            null,
                            null,
                            null
                    );
                    return executionLogRepository.save(executionLog);
                }))
                .doOnSuccess(executionLog -> log.info("Step starting log: {}", executionLog))
                .then();
    }

    @Override
    public Mono<Void> executeLoggingCompensatedStep(Saga saga, SagaStep sagaStep, Object response) {
        return serialize(response)
                .map(responseBody -> ExecutionLogFactory.of(saga, sagaStep, ExecutionStatus.COMPENSATED, null,
                        responseBody, null))
                .flatMap(executionLogRepository::save)
                .then();
    }

    @Override
    public Mono<Void> executeLoggingFailed(Saga saga, SagaStep sagaStep, Exception e) {
        ExecutionLog executionLog = ExecutionLogFactory.of(saga, sagaStep, ExecutionStatus.FAILED, null, null,
                e.getMessage());
        return executionLogRepository.save(executionLog).then();
    }

    private Mono<String> serialize(Object o) {
        if (o == null) return Mono.empty();

        try {
            return Mono.just(objectMapper.writeValueAsString(o));
        } catch (JsonProcessingException e) {
            log.warn("Ошибка сериализации ответа: {}", e.getMessage());
            return Mono.empty();
        }
    }

}
