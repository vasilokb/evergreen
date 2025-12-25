package aston.lab.orchestratorserver.service.step;

import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import reactor.core.publisher.Mono;

public interface StepService<T> {

    boolean supports(SagaStep step);

    Mono<T> executeStep(SagaStep step, LoanRequestIdDto loanRequestIdDto);

}
