package aston.lab.loanrequest.integration.kafka;

import static aston.lab.loanrequest.integration.kafka.TestConstantsForKafkaProducer.APPROVED_TOPIC;
import static aston.lab.loanrequest.integration.kafka.TestConstantsForKafkaProducer.CHANNEL;
import static aston.lab.loanrequest.integration.kafka.TestConstantsForKafkaProducer.MAIN_REQUEST_ID;
import static aston.lab.loanrequest.integration.kafka.TestConstantsForKafkaProducer.NAME_CLIENT;
import static aston.lab.loanrequest.integration.kafka.TestConstantsForKafkaProducer.RECIPIENT;
import static aston.lab.loanrequest.integration.kafka.TestConstantsForKafkaProducer.REJECTED_TOPIC;
import static aston.lab.loanrequest.integration.kafka.TestConstantsForKafkaProducer.REQUEST_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.data.repository.LoanRequestRepository;
import aston.lab.loanrequest.dto.LimitStatusPreliminaryApprovedRequestDto;
import aston.lab.loanrequest.dto.RequestStatusRejectedDto;
import aston.lab.loanrequest.dto.event.LimitStatusPreliminaryApprovedEvent;
import aston.lab.loanrequest.dto.event.RequestStatusRejectedEvent;
import aston.lab.loanrequest.service.mapper.LoanRequestDtoMapper;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.Header;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class KafkaProducerServiceImplTest {

    @Mock
    private LoanRequestDtoMapper loanRequestDtoMapper;

    @Mock
    private LoanRequestRepository loanRequestRepository;

    @InjectMocks
    private KafkaProducerServiceImpl kafkaProducerService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(kafkaProducerService, "limitsEventTopicName", APPROVED_TOPIC);
        ReflectionTestUtils.setField(kafkaProducerService, "rejectEventsTopicName", REJECTED_TOPIC);

        when(loanRequestRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(createMockLoanRequest()));
    }

    @Nested
    @DisplayName("Тесты для preliminary approved messages")
    class SendApprovedMessageTest {

        @Mock
        private KafkaTemplate<String, Object> approvedKafkaTemplate;

        private LimitStatusPreliminaryApprovedRequestDto requestDto;

        private ArgumentCaptor<ProducerRecord<String, Object>> recordCaptor;

        @BeforeEach
        void setUp() {
            ReflectionTestUtils.setField(
                    kafkaProducerService,
                    "limitStatusPreliminaryApprovedKafkaTemplate",
                    approvedKafkaTemplate);

            requestDto = new LimitStatusPreliminaryApprovedRequestDto(
                    RECIPIENT, CHANNEL, REQUEST_ID.toString());

            recordCaptor = ArgumentCaptor.forClass(ProducerRecord.class);

            when(loanRequestDtoMapper.toEvent(
                            any(LimitStatusPreliminaryApprovedRequestDto.class), any()))
                    .thenReturn(createMockLimitStatusPreliminaryApprovedEvent());

            when(approvedKafkaTemplate.send(any(ProducerRecord.class)))
                    .thenReturn(CompletableFuture.completedFuture(mock(SendResult.class)));
        }

        @Test
        @DisplayName("Должно отправляться в правильный топик")
        void shouldSendToCorrectTopic() {
            // when
            kafkaProducerService.sendKafkaMessage(requestDto);

            // then
            verifyKafkaTemplateInteractions();
            assertThat(recordCaptor.getValue().topic()).isEqualTo(APPROVED_TOPIC);
        }

        @Test
        @DisplayName("Должны быть установлены корректные заголовки")
        void shouldIncludeCorrectHeaders() {
            // when
            kafkaProducerService.sendKafkaMessage(requestDto);

            // then
            verifyKafkaTemplateInteractions();

            ProducerRecord<String, Object> record = recordCaptor.getValue();

            assertThat(record.headers())
                    .extracting(Header::key)
                    .containsExactlyInAnyOrder(
                            "serviceSource", "notificationID", "createTimestamp");

            Map<String, String> headersMap = new HashMap<>();
            for (Header header : record.headers()) {
                headersMap.put(header.key(), new String(header.value()));
            }

            assertThat(headersMap)
                    .containsEntry("serviceSource", "MS Limit")
                    .containsKey("notificationID")
                    .containsKey("createTimestamp");
        }

        @Test
        @DisplayName("Body LimitStatusPreliminaryApprovedEvent должно содержать корректные данные")
        void shouldHaveCorrectBodyForApprovedEvent() {
            // when
            kafkaProducerService.sendKafkaMessage(requestDto);

            // then
            verifyKafkaTemplateInteractions();

            LimitStatusPreliminaryApprovedEvent sentEvent = (LimitStatusPreliminaryApprovedEvent)
                    recordCaptor.getValue().value();

            assertThat(sentEvent.getBody())
                    .extracting(
                            LimitStatusPreliminaryApprovedEvent.Body::getRequestId,
                            LimitStatusPreliminaryApprovedEvent.Body::getMainRequestId,
                            LimitStatusPreliminaryApprovedEvent.Body::getNameClient,
                            LimitStatusPreliminaryApprovedEvent.Body::getStatus)
                    .containsExactly(REQUEST_ID.toString(), MAIN_REQUEST_ID, NAME_CLIENT, "DRAFT");
        }

        @Test
        @DisplayName("DTO должно корректно маппиться в событие")
        void shouldMapDtoCorrectly() {
            // when
            kafkaProducerService.sendKafkaMessage(requestDto);

            // then
            verifyKafkaTemplateInteractions();

            Object sentEvent = recordCaptor.getValue().value();
            assertThat(sentEvent)
                    .isInstanceOfSatisfying(LimitStatusPreliminaryApprovedEvent.class, event -> {
                        assertThat(event.getRecipient()).isEqualTo(RECIPIENT);
                        assertThat(event.getChannel()).isEqualTo(CHANNEL);
                    });
        }

        private LimitStatusPreliminaryApprovedEvent
                createMockLimitStatusPreliminaryApprovedEvent() {
            LimitStatusPreliminaryApprovedEvent mockEvent =
                    new LimitStatusPreliminaryApprovedEvent();
            mockEvent.setRecipient(RECIPIENT);
            mockEvent.setChannel(CHANNEL);
            mockEvent.setBody(new LimitStatusPreliminaryApprovedEvent.Body(
                    REQUEST_ID.toString(), MAIN_REQUEST_ID, NAME_CLIENT, "DRAFT"));
            return mockEvent;
        }

        private void verifyKafkaTemplateInteractions() {
            verify(approvedKafkaTemplate, times(1)).send(recordCaptor.capture());
        }
    }

    @Nested
    @DisplayName("Тесты для rejected messages")
    class SendRejectedMessageTest {

        @Mock
        private KafkaTemplate<String, Object> rejectedKafkaTemplate;

        private RequestStatusRejectedDto requestDto;

        private ArgumentCaptor<ProducerRecord<String, Object>> recordCaptor;

        @BeforeEach
        void setUp() {
            requestDto = new RequestStatusRejectedDto(CHANNEL, RECIPIENT, REQUEST_ID.toString());

            recordCaptor = ArgumentCaptor.forClass(ProducerRecord.class);

            ReflectionTestUtils.setField(
                    kafkaProducerService,
                    "requestStatusRejectedKafkaTemplate",
                    rejectedKafkaTemplate);

            when(loanRequestDtoMapper.toEvent(any(RequestStatusRejectedDto.class), any()))
                    .thenReturn(createMockRequestStatusRejectedEvent());

            when(rejectedKafkaTemplate.send(any(ProducerRecord.class)))
                    .thenReturn(CompletableFuture.completedFuture(mock(SendResult.class)));
        }

        @Test
        @DisplayName("Должно отправляться в правильный топик")
        void shouldSendToCorrectTopic() {
            // when
            kafkaProducerService.sendRejectedMessage(requestDto);

            // then
            verifyKafkaTemplateInteractions();
            assertThat(recordCaptor.getValue().topic()).isEqualTo(REJECTED_TOPIC);
        }

        @Test
        @DisplayName("Должны быть установлены корректные заголовки")
        void shouldIncludeCorrectHeaders() {
            // when
            kafkaProducerService.sendRejectedMessage(requestDto);

            // then
            verifyKafkaTemplateInteractions();

            ProducerRecord<String, Object> record = recordCaptor.getValue();

            assertThat(record.headers())
                    .extracting(Header::key)
                    .containsExactlyInAnyOrder(
                            "serviceSource", "notificationID", "createTimestamp");

            Map<String, String> headersMap = new HashMap<>();
            for (Header header : record.headers()) {
                headersMap.put(header.key(), new String(header.value()));
            }

            assertThat(headersMap)
                    .containsEntry("serviceSource", "MS LoanRequest")
                    .containsKey("notificationID")
                    .containsKey("createTimestamp");
        }

        @Test
        @DisplayName("Body RequestStatusRejectedEvent должно содержать корректные данные")
        void shouldHaveCorrectBodyForRejectedEvent() {
            // when
            kafkaProducerService.sendRejectedMessage(requestDto);

            // then
            verifyKafkaTemplateInteractions();

            RequestStatusRejectedEvent sentEvent =
                    (RequestStatusRejectedEvent) recordCaptor.getValue().value();

            assertThat(sentEvent.getBody())
                    .extracting(
                            RequestStatusRejectedEvent.Body::getRequestId,
                            RequestStatusRejectedEvent.Body::getMainRequestId,
                            RequestStatusRejectedEvent.Body::getNameClient,
                            RequestStatusRejectedEvent.Body::getStatus)
                    .containsExactly(
                            REQUEST_ID.toString(),
                            MAIN_REQUEST_ID,
                            NAME_CLIENT,
                            "REJECTED_BY_BANK_INITIATIVE");
        }

        @Test
        @DisplayName("DTO должно корректно маппиться в событие")
        void shouldMapDtoCorrectly() {
            // when
            kafkaProducerService.sendRejectedMessage(requestDto);

            // then
            verifyKafkaTemplateInteractions();

            Object sentEvent = recordCaptor.getValue().value();
            assertThat(sentEvent)
                    .isInstanceOfSatisfying(RequestStatusRejectedEvent.class, event -> {
                        assertThat(event.getRecipient()).isEqualTo(RECIPIENT);
                        assertThat(event.getChannel()).isEqualTo(CHANNEL);
                    });
        }

        private RequestStatusRejectedEvent createMockRequestStatusRejectedEvent() {
            RequestStatusRejectedEvent mockEvent = new RequestStatusRejectedEvent();
            mockEvent.setRecipient(RECIPIENT);
            mockEvent.setChannel(CHANNEL);
            mockEvent.setBody(new RequestStatusRejectedEvent.Body(
                    REQUEST_ID.toString(),
                    MAIN_REQUEST_ID,
                    NAME_CLIENT,
                    "REJECTED_BY_BANK_INITIATIVE"));
            return mockEvent;
        }

        private void verifyKafkaTemplateInteractions() {
            verify(rejectedKafkaTemplate, times(1)).send(recordCaptor.capture());
        }
    }

    private LoanRequest createMockLoanRequest() {
        LoanRequest mockLoanRequest = new LoanRequest();
        mockLoanRequest.setMainRequestId(MAIN_REQUEST_ID);
        mockLoanRequest.setNameClient(NAME_CLIENT);
        mockLoanRequest.setRequestId(REQUEST_ID);
        return mockLoanRequest;
    }
}
