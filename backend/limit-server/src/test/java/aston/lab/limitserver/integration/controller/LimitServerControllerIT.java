package aston.lab.limitserver.integration.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.limitserver.config.constant.HeaderName;
import aston.lab.limitserver.data.constant.DecisionStatus;
import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.data.repository.LoanLimitRepository;
import aston.lab.limitserver.dto.ApprovedAmountResponseDto;
import aston.lab.limitserver.dto.ApprovedRateResponseDto;
import aston.lab.limitserver.dto.ApprovedTermMonthsResponseDto;
import aston.lab.limitserver.dto.DecisionStatusRequestDto;
import aston.lab.limitserver.dto.DecisionStatusResponseDto;
import aston.lab.limitserver.dto.EnrichStatusRequestDto;
import aston.lab.limitserver.dto.ErrorDto;
import aston.lab.limitserver.dto.LoanRequestApprovedStatusResponseDto;
import aston.lab.limitserver.dto.LoanRequestIdDto;
import aston.lab.limitserver.integration.AbstractIntegrationTest;
import aston.lab.limitserver.integration.kafka.dto.LoanRequestApprovedNotificationDto;
import aston.lab.limitserver.integration.kafka.producer.LoanRequestStatusProducerService;
import aston.lab.limitserver.integration.orchestrator.dto.response.EnrichLoanRequestResponseDto;
import aston.lab.limitserver.integration.orchestrator.feign.OrchestratorFeignClient;
import aston.lab.limitserver.service.StatusService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class LimitServerControllerIT extends AbstractIntegrationTest {

    private static final String URL = "/api/v1.0/limit-service";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    LoanLimitRepository loanLimitRepository;

    @MockitoBean
    StatusService statusService;

    @MockitoBean
    OrchestratorFeignClient orchestratorFeignClient;

    @MockitoBean
    KafkaTemplate<String, LoanRequestApprovedNotificationDto> kafkaTemplate;

    @MockitoBean
    LoanRequestStatusProducerService loanRequestStatusProducerService;

    private UUID requestId;
    private LoanRequestIdDto loanRequestIdDto;
    private LoanLimit limit;

    @BeforeEach
    void init() {
        requestId = UUID.randomUUID();
        loanRequestIdDto = new LoanRequestIdDto(requestId);
        limit = LoanLimit.builder()
                .loanRequestId(requestId)
                .approvedAmount(BigDecimal.valueOf(100000000))
                .remainingAmount(BigDecimal.valueOf(100000000))
                .decisionDate(OffsetDateTime.now(ZoneOffset.UTC))
                .decisionStatus(DecisionStatus.APPROVED)
                .decisionValidUntil(OffsetDateTime.now().plusMonths(6))
                .managerId(UUID.randomUUID())
                .build();
    }

    @Nested
    class calculateLimit {

        String path = URL + "/calculate-limit";

        @Test
        @DisplayName("Успешный расчет лимита")
        void calculateLimitIsOk() throws Exception {

            doNothing().when(statusService).updateStatus(any());
            String requestBody = objectMapper.writeValueAsString(loanRequestIdDto);
            String responseJson = mockMvc.perform(
                            post(path).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            ApprovedAmountResponseDto responseDto =
                    objectMapper.readValue(responseJson, ApprovedAmountResponseDto.class);
            assertNotNull(responseDto.getApprovedAmount());
            assertTrue(responseDto.getApprovedAmount() >= 1000000);
        }

        @Test
        @DisplayName("Ошибка, так как лимит уже рассчитан")
        void BadRequest_WhenLimitAlreadyCalculated() throws Exception {

            String requestBody = objectMapper.writeValueAsString(loanRequestIdDto);
            loanLimitRepository.save(limit);
            String responseJson = mockMvc.perform(
                            post(path).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            ErrorDto responseDto = objectMapper.readValue(responseJson, ErrorDto.class);
            assertNotNull(responseDto.getMessage());
            assertEquals("Лимит уже существует", responseDto.getMessage());
        }
    }

    @Nested
    class calculateTermMonths {

        String path = URL + "/calculate-term";

        private final UUID xSagaId = UUID.randomUUID();

        @Test
        @DisplayName("Успешный расчет срока лимита")
        void calculateTermMonthIsOk() throws Exception {

            String requestBody = objectMapper.writeValueAsString(loanRequestIdDto);
            loanLimitRepository.save(limit);
            String responseJson = mockMvc.perform(post(path)
                            .header(HeaderName.X_SAGA_ID, xSagaId.toString())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(header().string(HeaderName.X_SAGA_ID, xSagaId.toString()))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            ApprovedTermMonthsResponseDto responseDto =
                    objectMapper.readValue(responseJson, ApprovedTermMonthsResponseDto.class);
            assertNotNull(responseDto.getApprovedTermMonths());
            assertTrue(responseDto.getApprovedTermMonths() >= 12);
        }

        @Test
        @DisplayName("Ошибка, так как лимит не найден")
        void NotFound_WhenLimitIsNotFound() throws Exception {

            String requestBody = objectMapper.writeValueAsString(loanRequestIdDto);
            String responseJson = mockMvc.perform(post(path)
                            .header(HeaderName.X_SAGA_ID, xSagaId.toString())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNotFound())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            ErrorDto responseDto = objectMapper.readValue(responseJson, ErrorDto.class);
            assertNotNull(responseDto.getMessage());
            assertEquals("Лимит не найден", responseDto.getMessage());
        }

        @Test
        @DisplayName("Срок лимита уже рассчитан  - успешный сценарий")
        void ok_WhenTermMonthIsAlreadyCalc() throws Exception {
            int APPROVED_TERM_MONTHS = 12;
            String requestBody = objectMapper.writeValueAsString(loanRequestIdDto);
            limit.setApprovedTermMonths(APPROVED_TERM_MONTHS);
            loanLimitRepository.save(limit);
            mockMvc.perform(post(path)
                            .header(HeaderName.X_SAGA_ID, xSagaId.toString())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(header().string(HeaderName.X_SAGA_ID, xSagaId.toString()))
                    .andExpect(jsonPath("$.approvedTermMonths").value(APPROVED_TERM_MONTHS));
        }
    }

    @Nested
    class calculateRate {

        String path = URL + "/rate";

        @Test
        @DisplayName("Успешный расчет процентной ставки лимита")
        void calculateRateIsOk() throws Exception {

            String requestBody = objectMapper.writeValueAsString(loanRequestIdDto);
            loanLimitRepository.save(limit);
            String responseJson = mockMvc.perform(post(path)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("X-Saga-ID", UUID.randomUUID())
                            .content(requestBody))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            ApprovedRateResponseDto responseDto =
                    objectMapper.readValue(responseJson, ApprovedRateResponseDto.class);
            assertNotNull(responseDto.getApprovedRate());
            assertTrue(responseDto.getApprovedRate() > 0);
        }

        @Test
        @DisplayName("Ошибка, так как лимит не найден")
        void NotFound_WhenLimitIsNotFound() throws Exception {

            String requestBody = objectMapper.writeValueAsString(loanRequestIdDto);
            String responseJson = mockMvc.perform(post(path)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("X-Saga-ID", UUID.randomUUID())
                            .content(requestBody))
                    .andExpect(status().isNotFound())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            ErrorDto responseDto = objectMapper.readValue(responseJson, ErrorDto.class);
            assertNotNull(responseDto.getMessage());
            assertEquals("Лимит не найден", responseDto.getMessage());
        }
    }

    @Nested
    class LimitControllerChangeStatus {

        String path = URL + "/status";

        @Test
        @DisplayName("Успешное изменение статуса лимита")
        void testChangeStatus() throws Exception {
            doNothing().when(statusService).updateStatus(any());
            LoanLimit fromRepo = loanLimitRepository.save(limit);
            DecisionStatusRequestDto decisionStatusRequestDto = DecisionStatusRequestDto.builder()
                    .decisionStatus(DecisionStatus.APPROVED)
                    .loanRequestId(requestId)
                    .build();
            DecisionStatusResponseDto expected = DecisionStatusResponseDto.builder()
                    .message("Статус лимита успешно изменен")
                    .decisionStatus("APPROVED")
                    .build();
            String requestBody = objectMapper.writeValueAsString(decisionStatusRequestDto);
            String responseJson = mockMvc.perform(patch(path)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().is2xxSuccessful())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            DecisionStatusResponseDto actual =
                    objectMapper.readValue(responseJson, DecisionStatusResponseDto.class);
            assertEquals(expected, actual);
        }

        @Test
        @DisplayName("Лимит не найден в БД")
        void testChangeStatusFail3() throws Exception {
            loanLimitRepository.save(limit);
            DecisionStatusRequestDto decisionStatusRequestDto = DecisionStatusRequestDto.builder()
                    .decisionStatus(DecisionStatus.APPROVED)
                    .loanRequestId(UUID.randomUUID())
                    .build();
            String requestBody = objectMapper.writeValueAsString(decisionStatusRequestDto);
            mockMvc.perform(patch(path)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Данные не найдены."));
        }
    }

    @Nested
    class enrichStatus {

        String path = URL + "/enrich-status";

        private EnrichStatusRequestDto enrichStatusRequestDto;
        private LoanRequestApprovedStatusResponseDto approvedStatusResponseDto;
        private EnrichLoanRequestResponseDto enrichResponseDto;
        private LoanLimit testLimit;

        @BeforeEach
        void init() {
            UUID testRequestId = UUID.randomUUID();

            testLimit = LoanLimit.builder()
                    .loanRequestId(testRequestId)
                    .approvedAmount(BigDecimal.valueOf(100000000))
                    .remainingAmount(BigDecimal.valueOf(100000000))
                    .approvedTermMonths(11)
                    .decisionDate(OffsetDateTime.now(ZoneOffset.UTC))
                    .decisionStatus(DecisionStatus.APPROVED)
                    .decisionValidUntil(OffsetDateTime.now().plusMonths(6))
                    .managerId(UUID.randomUUID())
                    .build();

            enrichStatusRequestDto = EnrichStatusRequestDto.builder()
                    .loanRequestId(testRequestId)
                    .mainRequestId(111000001000L)
                    .nameClient("ООО 'ИТехнологии'")
                    .status("Approved")
                    .build();

            enrichResponseDto = EnrichLoanRequestResponseDto.builder()
                    .requestId(testRequestId)
                    .nameClient("ООО 'ИТехнологии'")
                    .clientId(UUID.randomUUID())
                    .mainRequestId(111000001000L)
                    .status("Approved")
                    .recipient("client@example.com")
                    .build();

            approvedStatusResponseDto = LoanRequestApprovedStatusResponseDto.builder()
                    .loanRequestId(testRequestId)
                    .nameClient("ООО 'ИТехнологии'")
                    .approvedAmount(BigDecimal.valueOf(100000000))
                    .approvedTermMonths(11)
                    .status("Approved")
                    .mainRequestId(111000001000L)
                    .build();
        }

        @Test
        @DisplayName("Отправка сообщения об одобренном статусе заявки")
        void enrichStatusShouldReturn200() throws Exception {
            LoanLimit savedLimit = loanLimitRepository.save(testLimit);
            assertNotNull(savedLimit.getLimitId());

            when(orchestratorFeignClient.enrichLoanRequest(anyList()))
                    .thenReturn(List.of(enrichResponseDto));

            doNothing()
                    .when(loanRequestStatusProducerService)
                    .sendLoanRequestApprovedStatus(any(EnrichStatusRequestDto.class));
            String requestBody = objectMapper.writeValueAsString(enrichStatusRequestDto);

            String response = mockMvc.perform(
                            post(path).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            LoanRequestApprovedStatusResponseDto actual =
                    objectMapper.readValue(response, LoanRequestApprovedStatusResponseDto.class);

            assertEquals(approvedStatusResponseDto.getLoanRequestId(), actual.getLoanRequestId());
            assertEquals(approvedStatusResponseDto.getNameClient(), actual.getNameClient());
            assertEquals(approvedStatusResponseDto.getMainRequestId(), actual.getMainRequestId());
            assertEquals(approvedStatusResponseDto.getStatus(), actual.getStatus());
            assertEquals(approvedStatusResponseDto.getApprovedAmount(), actual.getApprovedAmount());
            assertEquals(
                    approvedStatusResponseDto.getApprovedTermMonths(),
                    actual.getApprovedTermMonths());

            verify(loanRequestStatusProducerService, times(1))
                    .sendLoanRequestApprovedStatus(any(EnrichStatusRequestDto.class));
        }

        @Test
        @DisplayName(
                "Попытка отправки сообщения об одобренном статусе заявки, когда заявки нет в БД")
        void enrichStatusShouldReturn404() throws Exception {
            enrichStatusRequestDto.setLoanRequestId(UUID.randomUUID());
            String requestBody = objectMapper.writeValueAsString(enrichStatusRequestDto);
            mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Данные не найдены."));
        }
    }
}
