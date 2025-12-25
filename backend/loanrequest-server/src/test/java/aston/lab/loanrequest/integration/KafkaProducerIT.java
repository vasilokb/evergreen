package aston.lab.loanrequest.integration;

import static aston.lab.loanrequest.integration.kafka.TestConstantsForKafkaProducer.APPROVED_TOPIC;
import static aston.lab.loanrequest.integration.kafka.TestConstantsForKafkaProducer.CHANNEL;
import static aston.lab.loanrequest.integration.kafka.TestConstantsForKafkaProducer.RECIPIENT;
import static aston.lab.loanrequest.integration.kafka.TestConstantsForKafkaProducer.REJECTED_TOPIC;
import static org.assertj.core.api.Assertions.assertThat;

import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.dto.LimitStatusPreliminaryApprovedRequestDto;
import aston.lab.loanrequest.dto.LoanRequestDto;
import aston.lab.loanrequest.dto.RequestStatusRejectedDto;
import aston.lab.loanrequest.dto.event.LimitStatusPreliminaryApprovedEvent;
import aston.lab.loanrequest.dto.event.RequestStatusRejectedEvent;
import aston.lab.loanrequest.integration.kafka.KafkaProducerService;
import aston.lab.loanrequest.it.AbstractIntegrationTest;
import aston.lab.loanrequest.service.impl.LoanRequestServiceImpl;
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest
@Transactional
@AutoConfigureTestEntityManager
@DirtiesContext
public class KafkaProducerIT extends AbstractIntegrationTest {

    @Container
    static final KafkaContainer kafka = new KafkaContainer(
                    DockerImageName.parse("confluentinc/cp-kafka:7.3.0"))
            .waitingFor(Wait.forListeningPort().withStartupTimeout(Duration.ofMinutes(2)));

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.kafka.producer.acks", () -> "all");
        registry.add("spring.kafka.admin.properties.request.timeout.ms", () -> "5000");
        registry.add("spring.kafka.admin.properties.retries", () -> "3");
        registry.add("spring.kafka.consumer.properties.spring.json.trusted.packages", () -> "*");
    }

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @Autowired
    private LoanRequestServiceImpl loanRequestService;

    @Autowired
    private TestEntityManager testEntityManager;

    private static UUID requestId;

    @BeforeEach
    void setUp() {
        LoanRequestDto dto = LoanRequestDto.builder()
                .clientId(UUID.randomUUID())
                .nameClient("Test Company")
                .formOwnership("Общество с ограниченной ответственностью")
                .innClient("1234567890")
                .ogrnClient("1234567890123")
                .okvedClient("62.01")
                .termMonths(24)
                .amount(5000000)
                .purpose("Пополнение оборотных средств")
                .pledge("поручительство учредителей с общей долей 100% УК")
                .managerId(UUID.randomUUID())
                .build();

        LoanRequest saved = loanRequestService.createLoanRequest(dto);
        requestId = saved.getRequestId();
        testEntityManager.flush();
    }

    @Test
    void whenSendMessage_thenSuccessfullyProduced() throws Exception {
        LimitStatusPreliminaryApprovedRequestDto requestDto =
                new LimitStatusPreliminaryApprovedRequestDto(
                        RECIPIENT, CHANNEL, requestId.toString());

        kafkaProducerService.sendKafkaMessage(requestDto);

        try (Consumer<String, Object> consumer = createTestConsumer(APPROVED_TOPIC)) {
            ConsumerRecords<String, Object> records = consumer.poll(Duration.ofSeconds(10));

            assertThat(records).isNotEmpty();
            ConsumerRecord<String, Object> record = records.iterator().next();

            assertThat(record.value())
                    .isInstanceOfSatisfying(LimitStatusPreliminaryApprovedEvent.class, event -> {
                        assertThat(event.getRecipient()).isEqualTo(RECIPIENT);
                        assertThat(event.getChannel()).isEqualTo(CHANNEL);
                    });
        }
    }

    @Test
    void whenSendRejectedMessage_thenSuccessfullyProduced() throws Exception {
        RequestStatusRejectedDto requestDto =
                new RequestStatusRejectedDto(CHANNEL, RECIPIENT, requestId.toString());

        kafkaProducerService.sendRejectedMessage(requestDto);

        try (Consumer<String, Object> consumer = createTestConsumer(REJECTED_TOPIC)) {
            ConsumerRecords<String, Object> records = consumer.poll(Duration.ofSeconds(10));

            assertThat(records).isNotEmpty();
            ConsumerRecord<String, Object> record = records.iterator().next();

            assertThat(record.value())
                    .isInstanceOfSatisfying(RequestStatusRejectedEvent.class, event -> {
                        assertThat(event.getRecipient()).isEqualTo(RECIPIENT);
                        assertThat(event.getChannel()).isEqualTo(CHANNEL);
                    });
        }
    }

    private Consumer<String, Object> createTestConsumer(String topicName) {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-group-" + UUID.randomUUID());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        props.put(JsonDeserializer.TRUSTED_PACKAGES, "*");

        Consumer<String, Object> consumer =
                new DefaultKafkaConsumerFactory<String, Object>(props).createConsumer();
        consumer.subscribe(Collections.singletonList(topicName));
        return consumer;
    }
}
