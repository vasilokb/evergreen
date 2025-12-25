package aston.lab.currentaccount.service.outbox;

import aston.lab.currentaccount.dto.ClosureReasonDto;
import aston.lab.currentaccount.integration.kafka.producer.outbox.model.OutboxEvent;
import aston.lab.currentaccount.integration.kafka.producer.outbox.repository.OutboxEventRepository;
import aston.lab.currentaccount.integration.kafka.producer.outbox.service.OutboxService;
import aston.lab.currentaccount.service.validator.ValidationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unit-тесты для OutboxService")
public class OutboxServiceTest {

    /**=======================================dependencies==========================================*/

    @Mock
    OutboxEventRepository repository;

    @Spy
    ValidationService validator;

    @Spy
    ObjectMapper objectMapper;

    ObjectMapper mapper = new ObjectMapper();

    @InjectMocks
    OutboxService service;

    /**=======================================dependencies==========================================*/
    /**===========================================tests=============================================*/

    @Test
    @DisplayName("Успешная подготовка и отправка в репо")
    void prepareAndSaveToOutboxSuccess(){
        service.prepareAndSaveToOutbox(dto, topic);
        verify(repository, times(1)).save(eq(event));
    }

    @ParameterizedTest
    @MethodSource("provideNullParametersToPrepareAndSaveToOutbox")
    @DisplayName("null параметры на входе")
    void prepareAndSaveToOutboxNullParameters(ClosureReasonDto dto, String topic){
        assertThrows(IllegalArgumentException.class, () -> service.prepareAndSaveToOutbox(dto, topic));
    }

    /**===========================================tests=============================================*/
    /**========================================data providers=======================================*/

    String prepareJsonDto(Object dto){
        try {
            return mapper.writeValueAsString(dto);
        } catch (JsonProcessingException e) {
            return "Something went wrong";
        }
    }

    private static Stream<Arguments> provideNullParametersToPrepareAndSaveToOutbox(){
        return Stream.of(
                Arguments.of(dto, null),
                Arguments.of(null, topic)
        );
    }

    /**========================================data providers=======================================*/
    /**==========================================test data==========================================*/

    static String topic = "some-topic";
    static ClosureReasonDto dto = new ClosureReasonDto(12, "Запрос клиента", "Клиент потребовал закрыть счёт");
    String serializedDto = prepareJsonDto(dto);
    OutboxEvent event = new OutboxEvent(null, topic, serializedDto, null);

    /**==========================================test data==========================================*/
}
