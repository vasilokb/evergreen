package aston.lab.loanrequest.configuration.kafka;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import aston.lab.loanrequest.it.AbstractIntegrationTest;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.aggregator.ArgumentsAccessor;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@DirtiesContext
public class KafkaProducerConfigTest extends AbstractIntegrationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @ParameterizedTest
    @MethodSource("kafkaBeanNamesProvider")
    void whenContextLoads_thenKafkaBeansAvailable(ArgumentsAccessor arguments) {
        ProducerFactory<String, Object> producerFactory =
                applicationContext.getBean(arguments.getString(0), ProducerFactory.class);
        KafkaTemplate<String, Object> kafkaTemplate =
                applicationContext.getBean(arguments.getString(1), KafkaTemplate.class);
        assertNotNull(producerFactory);
        assertNotNull(kafkaTemplate);
    }

    private static Stream<Arguments> kafkaBeanNamesProvider() {
        return Stream.of(
                Arguments.of(
                        "statusPreliminaryApprovedProducerFactory",
                        "statusPreliminaryApprovedKafkaTemplate"),
                Arguments.of("statusRejectedProducerFactory", "statusRejectedKafkaTemplate"));
    }
}
