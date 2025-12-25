package aston.lab.orchestratorserver.service.step.impl;

import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.service.step.StepFactory;
import aston.lab.orchestratorserver.service.step.StepService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StepFactoryImpl implements StepFactory {

    private final List<StepService<?>> stepServices;

    public Mono<StepService<?>> getStepService(SagaStep sagaStep) {
        return Mono.defer(() ->
                stepServices.stream()
                        .filter(stepService -> stepService.supports(sagaStep))
                        .findFirst()
                        .map(Mono::just)
                        .orElseGet(() -> Mono.error(new IllegalArgumentException("Данный шаг не поддерживается")))
        );
    }

}
