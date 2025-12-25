// package aston.lab.orchestratorserver.service.step;
//
// import aston.lab.orchestratorserver.config.ConfigFeignClient;
// import aston.lab.orchestratorserver.data.dto.ApprovedAmountResponseDto;
// import aston.lab.orchestratorserver.data.model.SagaStep;
// import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
// import aston.lab.orchestratorserver.integration.feign.LoanRequestFeignClient;
// import aston.lab.orchestratorserver.service.step.impl.limit.approval.UpdateLoanStatusStepService;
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
// public class UpdateLoanStatusStepServiceTest {
//
//    @Mock
//    private ConfigFeignClient configFeignClient;
//
//    @Mock
//    private LoanRequestFeignClient loanRequestFeignClient;
//
//    @InjectMocks
//    private UpdateLoanStatusStepService updateLoanStatusStepService;
//
//    private final UUID requestId = UUID.randomUUID();
//    private final LoanRequestIdDto loanRequestIdDto = new LoanRequestIdDto(requestId);
//    private final String endpoint = "/api/v1.0/loanrequest-service/status";
//
//    @Test
//    void support_ShouldReturnTrueForStepOrder1() {
//        SagaStep step = new SagaStep();
//        step.setStepOrder(4);
//
//        boolean result = updateLoanStatusStepService.supports(step);
//
//        assertThat(result).isTrue();
//    }
//
//    @Test
//    void support_ShouldReturnFalseForOtherStepOrders() {
//        SagaStep step = new SagaStep();
//        step.setStepOrder(2);
//
//        boolean result = updateLoanStatusStepService.supports(step);
//
//        assertThat(result).isFalse();
//    }
//
//    @Test
//    void executeStep_ShouldCallFeignClientCorrectly() {
//        SagaStep step = new SagaStep();
//        step.setStepOrder(4);
//        step.setActionEndpoint(endpoint);
//
//        ApprovedAmountResponseDto responseDto = new ApprovedAmountResponseDto(500_000);
//        when(configFeignClient.getLoanRequestFeignClient()).thenReturn(loanRequestFeignClient);
//        when(loanRequestFeignClient.updateStatus(endpoint,
// loanRequestIdDto)).thenReturn(responseDto);
//
//        Object result = updateLoanStatusStepService.executeStep(step, loanRequestIdDto);
//
//        assertThat(result).isEqualTo(responseDto);
//        verify(configFeignClient).getLoanRequestFeignClient();
//        verify(loanRequestFeignClient).updateStatus(endpoint, loanRequestIdDto);
//    }
//
//    @Test
//    void executeStep_ShouldThrowExceptionWhenFeignCallFails() {
//        SagaStep step = new SagaStep();
//        step.setStepOrder(4);
//        step.setActionEndpoint(endpoint);
//
//        when(configFeignClient.getLoanRequestFeignClient()).thenReturn(loanRequestFeignClient);
//        when(loanRequestFeignClient.updateStatus(anyString(), any(LoanRequestIdDto.class)))
//                .thenThrow(new RuntimeException("Feign client error"));
//
//        assertThrows(RuntimeException.class, () -> updateLoanStatusStepService.executeStep(step,
// loanRequestIdDto));
//    }
//
// }
