// package aston.lab.orchestratorserver.service.step;
//
// import aston.lab.orchestratorserver.data.model.SagaStep;
// import aston.lab.orchestratorserver.service.step.impl.StepFactoryImpl;
// import static org.assertj.core.api.Assertions.assertThat;
// import static org.junit.jupiter.api.Assertions.assertThrows;
// import org.junit.jupiter.api.Disabled;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import static org.mockito.Mockito.when;
// import org.mockito.junit.jupiter.MockitoExtension;
// import java.util.List;
//
// @Disabled
// @ExtendWith(MockitoExtension.class)
// public class StepFactoryTest {
//
//    @Mock
//    private StepService stepService1;
//
//    @Mock
//    private StepService stepService2;
//
//    @InjectMocks
//    private StepFactoryImpl stepFactory;
//
//    private static final SagaStep SAGA_STEP = new SagaStep();
//
//    @Test
//    void getStepService_ShouldReturnCorrectService() {
//        when(stepService1.supports(SAGA_STEP)).thenReturn(true);
//        stepFactory = new StepFactoryImpl(List.of(stepService1, stepService2));
//
//        StepService result = stepFactory.getStepService(SAGA_STEP);
//
//        assertThat(result).isEqualTo(stepService1);
//        assertThat(result).isNotEqualTo(stepService2);
//    }
//
//    @Test
//    void getStepService_ShouldThrowWhenNoServiceSupportsStep() {
//        stepFactory = new StepFactoryImpl(List.of(stepService1, stepService2));
//
//        assertThrows(IllegalArgumentException.class, () -> stepFactory.getStepService(SAGA_STEP));
//    }
//
// }
