package aston.lab.orchestratorserver.service.step.impl;

import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.service.step.StepFactory;
import aston.lab.orchestratorserver.service.step.StepService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StepFactoryImpl implements StepFactory {

    private final List<StepService> stepServices;

    @Override
    public StepService getStepService(SagaStep sagaStep) {
        return stepServices.stream()
                .filter(stepService -> stepService.supports(sagaStep))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Данный шаг не поддерживается"));
    }
}
