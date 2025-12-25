// package aston.lab.orchestratorserver.service.step;
//
// import aston.lab.orchestratorserver.config.ConfigFeignClient;
// import aston.lab.orchestratorserver.data.dto.ApprovedTermMonthsResponseDto;
// import aston.lab.orchestratorserver.data.model.SagaStep;
// import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
// import aston.lab.orchestratorserver.integration.feign.LimitFeignClient;
//
// import aston.lab.orchestratorserver.service.step.impl.limit.approval.CalculateTermStepService;
// import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
// import static org.junit.jupiter.api.Assertions.assertThrows;
// import org.junit.jupiter.api.Disabled;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.ArgumentMatchers.anyString;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import static org.mockito.Mockito.verify;
// import static org.mockito.Mockito.when;
// import org.mockito.junit.jupiter.MockitoExtension;
// import java.util.UUID;
//
// @Disabled
// @ExtendWith(MockitoExtension.class)
// public class CalculateTermStepServiceTest {
//
//    @Mock
//    private ConfigFeignClient configFeignClient;
//
//    @Mock
//    private LimitFeignClient limitFeignClient;
//
//    @InjectMocks
//    private CalculateTermStepService calculateTermStepService;
//
//    private final UUID requestId = UUID.randomUUID();
//    private final LoanRequestIdDto loanRequestIdDto = new LoanRequestIdDto(requestId);
//    private final String endpoint = "/api/v1.0/limit-service/calculate-term";
//
//    @Test
//    void support_ShouldReturnTrueForStepOrder1() {
//        SagaStep step = new SagaStep();
//        step.setStepOrder(2);
//
//        boolean result = calculateTermStepService.supports(step);
//
//        assertThat(result).isTrue();
//    }
//
//    @Test
//    void support_ShouldReturnFalseForOtherStepOrders() {
//        SagaStep step = new SagaStep();
//        step.setStepOrder(1);
//
//        boolean result = calculateTermStepService.supports(step);
//
//        assertThat(result).isFalse();
//    }
//
//    @Test
//    void executeStep_ShouldCallFeignClientCorrectly() {
//        SagaStep step = new SagaStep();
//        step.setStepOrder(2);
//        step.setActionEndpoint(endpoint);
//
//        ApprovedTermMonthsResponseDto responseDto = new ApprovedTermMonthsResponseDto(12);
//        when(configFeignClient.getLimitFeignClient()).thenReturn(limitFeignClient);
//        when(limitFeignClient.calculateTerm(endpoint, loanRequestIdDto)).thenReturn(responseDto);
//
//        Object result = calculateTermStepService.executeStep(step, loanRequestIdDto);
//
//        assertThat(result).isEqualTo(responseDto);
//        verify(configFeignClient).getLimitFeignClient();
//        verify(limitFeignClient).calculateTerm(endpoint, loanRequestIdDto);
//    }
//
//    @Test
//    void executeStep_ShouldThrowExceptionWhenFeignCallFails() {
//        SagaStep step = new SagaStep();
//        step.setStepOrder(2);
//        step.setActionEndpoint(endpoint);
//
//        when(configFeignClient.getLimitFeignClient()).thenReturn(limitFeignClient);
//        when(limitFeignClient.calculateTerm(anyString(), any(LoanRequestIdDto.class)))
//                .thenThrow(new RuntimeException("Feign client error"));
//
//        assertThrows(RuntimeException.class, () -> calculateTermStepService.executeStep(step,
// loanRequestIdDto));
//    }
//
// }
