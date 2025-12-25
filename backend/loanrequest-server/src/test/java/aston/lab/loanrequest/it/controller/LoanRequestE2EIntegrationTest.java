package aston.lab.loanrequest.it.controller;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.loanrequest.data.constant.FormOwnership;
import aston.lab.loanrequest.data.constant.Purpose;
import aston.lab.loanrequest.data.constant.Status;
import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.data.repository.LoanRequestRepository;
import aston.lab.loanrequest.dto.ChangeLoanRequestStatusRequestDto;
import aston.lab.loanrequest.dto.LoanRequestDto;
import aston.lab.loanrequest.dto.LoanRequestInfoResponseDto;
import aston.lab.loanrequest.dto.LoanRequestLimitResponseDto;
import aston.lab.loanrequest.dto.LoanRequestUnderReviewResponseDto;
import aston.lab.loanrequest.dto.MessageResponseDto;
import aston.lab.loanrequest.integration.client.feign.ClientServiceFeignClient;
import aston.lab.loanrequest.integration.limit.dto.request.LimitRequestLoanRequestIds;
import aston.lab.loanrequest.integration.limit.dto.response.LimitFilteredResponseDto;
import aston.lab.loanrequest.integration.limit.feign.LimitFeignClient;
import aston.lab.loanrequest.it.AbstractIntegrationTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import net.minidev.json.JSONObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

class LoanRequestE2EIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ClientServiceFeignClient clientServiceFeignClient;

    @MockitoBean
    private LimitFeignClient limitFeignClient;

    @Autowired
    private LoanRequestRepository loanRequestRepository;

    private static final UUID REQUEST_ID = UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d1");

    private static final String GET_LOAN_REQUEST_INFO_BY_ID =
            "/api/v1.0/loanrequest-service/search/{requestId}";

    private static final String CHANGE_LOAN_REQUEST_STATUS =
            "/api/v1.0/loanrequest-service/change-status";

    private static final String GET_LOAN_REQUEST_STATUS_MONITORING =
            "/api/v1.0/loanrequest-service/status";

    private static final String SEND_LOAN_REQUEST_UNDER_REVIEW =
            "/api/v1.0/loanrequest-service/send/{requestId}";

    private static final LoanRequest LOAN_REQUEST = LoanRequest.builder()
            .requestId(REQUEST_ID)
            .mainRequestId(111000001000L)
            .createDate(OffsetDateTime.of(LocalDateTime.of(2025, 3, 13, 10, 0, 28), ZoneOffset.UTC))
            .amount(BigDecimal.valueOf(5000000))
            .termMonths((short) 24)
            .purpose(Purpose.fromValue("Пополнение оборотных средств"))
            .closeDate(OffsetDateTime.of(LocalDateTime.of(2025, 3, 13, 10, 0, 28), ZoneOffset.UTC)
                    .plusMonths(24))
            .status(Status.APPROVED)
            .pledge("поручительство учредителей с общей долей 100% УК")
            .comment("готовность предоставления залогового обеспечения")
            .clientId(UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d3"))
            .nameClient("ООО 'ИТехнологии'")
            .formOwnership(FormOwnership.OOO)
            .innClient("1234567890")
            .ogrnClient("1234567890123")
            .okvedClient("62.01")
            .managerId(UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d9"))
            .build();

    private static final LoanRequestInfoResponseDto LOAN_REQUEST_INFO_RESPONSE_DTO =
            LoanRequestInfoResponseDto.builder()
                    .requestId(REQUEST_ID)
                    .amount(BigDecimal.valueOf(5000000.0))
                    .termMonths(24)
                    .purpose("Пополнение оборотных средств")
                    .pledge("поручительство учредителей с общей долей 100% УК")
                    .comment("готовность предоставления залогового обеспечения")
                    .nameClient("ООО 'ИТехнологии'")
                    .formOwnership(FormOwnership.OOO.getName())
                    .innClient("1234567890")
                    .ogrnClient("1234567890123")
                    .okvedClient("62.01")
                    .build();

    private static final ChangeLoanRequestStatusRequestDto CHANGE_LOAN_REQUEST_STATUS_REQUEST_DTO =
            ChangeLoanRequestStatusRequestDto.builder()
                    .requestId(LOAN_REQUEST.getRequestId())
                    .status(Status.REJECTED_BY_BANK_INITIATIVE.name())
                    .build();

    private static final MessageResponseDto RESPONSE_DTO =
            new MessageResponseDto("Статус заявки успешно изменен");

    private static final LoanRequestLimitResponseDto LOAN_REQUEST_LIMIT_RESPONSE_DTO =
            LoanRequestLimitResponseDto.builder()
                    .mainRequestId(111000001000L)
                    .nameClient("ООО 'ИТехнологии'")
                    .innClient("1234567890")
                    .amount(BigDecimal.valueOf(5000000))
                    .termMonths(24)
                    .purpose("Пополнение оборотных средств")
                    .createDate(LOAN_REQUEST.getCreateDate())
                    .closeDate(LOAN_REQUEST.getCloseDate())
                    .status(LoanRequestLimitResponseDto.StatusEnum.APPROVED)
                    .approvedAmount(BigDecimal.valueOf(89400000))
                    .approvedTermMonths(0)
                    .build();

    private static final LimitFilteredResponseDto LIMIT_FILTERED_RESPONSE_DTO =
            LimitFilteredResponseDto.builder()
                    .loanRequestId(LOAN_REQUEST.getRequestId())
                    .approvedAmount(LOAN_REQUEST_LIMIT_RESPONSE_DTO.getApprovedAmount())
                    .approvedTermMonths(LOAN_REQUEST_LIMIT_RESPONSE_DTO.getApprovedTermMonths())
                    .build();

    private static final LoanRequestUnderReviewResponseDto REQUEST_UNDER_REVIEW_DTO =
            LoanRequestUnderReviewResponseDto.builder()
                    .requestId(REQUEST_ID)
                    .status(Status.DRAFT.name())
                    .build();

    private LoanRequest addToDb() {
        LoanRequest loanRequest = LoanRequest.builder()
                .mainRequestId(1L)
                .requestId(UUID.randomUUID())
                .amount(new BigDecimal(10000))
                .clientId(UUID.randomUUID())
                .innClient("100000")
                .nameClient("NAMECLIENT")
                .ogrnClient("1234567890123")
                .okvedClient("ОКВЕД")
                .createDate(OffsetDateTime.now())
                .formOwnership(FormOwnership.OOO)
                .managerId(UUID.randomUUID())
                .pledge("поручители")
                .purpose(Purpose.fromValue("Расширение бизнеса"))
                .status(Status.APPROVED)
                .termMonths((short) 12)
                .build();

        return loanRequestRepository.save(loanRequest);
    }

    @Nested
    @DisplayName("Тесты для метода getLoanRequest")
    class GetLoanRequest {

        @Test
        @DisplayName("Успешное получение информации о заявке на кредит по ID")
        void getLoanRequest_ShouldReturnOk_WhenRequestIsValid() throws Exception {

            loanRequestRepository.save(LOAN_REQUEST);

            mockMvc.perform(get(GET_LOAN_REQUEST_INFO_BY_ID, REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath(
                            "$.requestId",
                            is(LOAN_REQUEST_INFO_RESPONSE_DTO.getRequestId().toString())))
                    .andExpect(jsonPath(
                            "$.nameClient", is(LOAN_REQUEST_INFO_RESPONSE_DTO.getNameClient())))
                    .andExpect(jsonPath(
                            "$.innClient", is(LOAN_REQUEST_INFO_RESPONSE_DTO.getInnClient())))
                    .andExpect(jsonPath(
                            "$.amount",
                            is(LOAN_REQUEST_INFO_RESPONSE_DTO.getAmount().doubleValue())))
                    .andExpect(jsonPath(
                            "$.termMonths", is(LOAN_REQUEST_INFO_RESPONSE_DTO.getTermMonths())))
                    .andExpect(
                            jsonPath("$.purpose", is(LOAN_REQUEST_INFO_RESPONSE_DTO.getPurpose())))
                    .andExpect(jsonPath("$.pledge", is(LOAN_REQUEST_INFO_RESPONSE_DTO.getPledge())))
                    .andExpect(
                            jsonPath("$.comment", is(LOAN_REQUEST_INFO_RESPONSE_DTO.getComment())))
                    .andExpect(jsonPath(
                            "$.formOwnership",
                            is(LOAN_REQUEST_INFO_RESPONSE_DTO.getFormOwnership())))
                    .andExpect(jsonPath(
                            "$.ogrnClient", is(LOAN_REQUEST_INFO_RESPONSE_DTO.getOgrnClient())))
                    .andExpect(jsonPath(
                            "$.okvedClient", is(LOAN_REQUEST_INFO_RESPONSE_DTO.getOkvedClient())));
        }

        @Test
        @DisplayName("Ошибка 404 при попытке получения информации о заявке на кредит.")
        void getLoanRequest_ShouldReturnNotFound_WhenRequestNotFound() throws Exception {
            mockMvc.perform(get(GET_LOAN_REQUEST_INFO_BY_ID, UUID.randomUUID()))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message")
                            .value("Сервер не может найти данные согласно запросу."));
        }

        @Test
        @DisplayName("Ошибка 400 при попытке выполнения запроса с невалидным параметром requestId")
        void getLoanRequest_ShouldReturnBadRequest_WhenInvalidRequestId() throws Exception {
            mockMvc.perform(get(GET_LOAN_REQUEST_INFO_BY_ID, "InvalidId"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }
    }

    @Nested
    @DisplayName("Тесты для метода changeStatusesForLoanRequests")
    class ChangeStatusesForLoanRequests {

        @Test
        @DisplayName("Изменение статуса заявки")
        void changeLoanRequestStatus_Success_ReturnStatusOk() throws Exception {
            loanRequestRepository.save(LOAN_REQUEST);
            String dtoJson =
                    objectMapper.writeValueAsString(CHANGE_LOAN_REQUEST_STATUS_REQUEST_DTO);
            mockMvc.perform(patch(CHANGE_LOAN_REQUEST_STATUS)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(dtoJson))
                    .andExpect(jsonPath("$.message").value(RESPONSE_DTO.getMessage()))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Заявка не найдена")
        void changeLoanRequestStatus_Fail_ReturnStatusNotFound() throws Exception {
            loanRequestRepository.save(LOAN_REQUEST);
            CHANGE_LOAN_REQUEST_STATUS_REQUEST_DTO.setRequestId(UUID.randomUUID());
            String dtoJson =
                    objectMapper.writeValueAsString(CHANGE_LOAN_REQUEST_STATUS_REQUEST_DTO);
            mockMvc.perform(patch(CHANGE_LOAN_REQUEST_STATUS)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(dtoJson))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Не все параметры переданы")
        void changeLoanRequestStatus_Fail_ReturnStatusBadRequest() throws Exception {
            loanRequestRepository.save(LOAN_REQUEST);
            ChangeLoanRequestStatusRequestDto dto = ChangeLoanRequestStatusRequestDto.builder()
                    .requestId(LOAN_REQUEST.getRequestId())
                    .build();
            mockMvc.perform(patch(CHANGE_LOAN_REQUEST_STATUS)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("Тесты для метода getAllLoanRequestsWithLimits")
    class GetAllLoanRequestsWithLimits {

        @Test
        @DisplayName("Мониторинг состояния заявки")
        void getLoanRequestStatusMonitoringSuccess() throws Exception {
            loanRequestRepository.save(LOAN_REQUEST);
            when(limitFeignClient.getLimitInfo(any(LimitRequestLoanRequestIds.class)))
                    .thenReturn(ResponseEntity.ok(List.of(LIMIT_FILTERED_RESPONSE_DTO)));

            mockMvc.perform(get(GET_LOAN_REQUEST_STATUS_MONITORING)
                            .param("clientId", LOAN_REQUEST.getClientId().toString()))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath(
                            "$[0].mainRequestId",
                            is(LOAN_REQUEST_LIMIT_RESPONSE_DTO.getMainRequestId())))
                    .andExpect(jsonPath(
                            "$[0].nameClient", is(LOAN_REQUEST_LIMIT_RESPONSE_DTO.getNameClient())))
                    .andExpect(jsonPath(
                            "$[0].innClient", is(LOAN_REQUEST_LIMIT_RESPONSE_DTO.getInnClient())))
                    .andExpect(jsonPath(
                            "$[0].amount",
                            is(LOAN_REQUEST_LIMIT_RESPONSE_DTO.getAmount().doubleValue())))
                    .andExpect(jsonPath(
                            "$[0].termMonths", is(LOAN_REQUEST_LIMIT_RESPONSE_DTO.getTermMonths())))
                    .andExpect(jsonPath(
                            "$[0].purpose", is(LOAN_REQUEST_LIMIT_RESPONSE_DTO.getPurpose())))
                    .andExpect(jsonPath(
                            "$[0].createDate",
                            is(LOAN_REQUEST_LIMIT_RESPONSE_DTO.getCreateDate().toString())))
                    .andExpect(jsonPath(
                            "$[0].closeDate",
                            is(LOAN_REQUEST_LIMIT_RESPONSE_DTO.getCloseDate().toString())))
                    .andExpect(jsonPath(
                            "$[0].status",
                            is(LOAN_REQUEST_LIMIT_RESPONSE_DTO.getStatus().name())))
                    .andExpect(jsonPath(
                            "$[0].approvedAmount",
                            is(LOAN_REQUEST_LIMIT_RESPONSE_DTO
                                    .getApprovedAmount()
                                    .intValue())))
                    .andExpect(jsonPath(
                            "$[0].approvedTermMonths",
                            is(LOAN_REQUEST_LIMIT_RESPONSE_DTO.getApprovedTermMonths())));
        }

        @Test
        @DisplayName("Возвращает 404, когда ничего не было сохранено в БД")
        void getLoanRequestStatusMonitoringFail() throws Exception {
            UUID clientId = UUID.randomUUID();
            List<String> statuses = List.of(Status.APPROVED.name());

            mockMvc.perform(get(GET_LOAN_REQUEST_STATUS_MONITORING)
                            .param("clientId", clientId.toString())
                            .param("status", statuses.toArray(new String[0])))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Тесты для метода sendLoanRequestOnReview")
    class SendLoanRequestOnReview {

        @Test
        @DisplayName("Отправка заявки на рассмотрение")
        void sendLoanRequestOnReview_ReturnStatusOk() throws Exception {
            loanRequestRepository.save(LOAN_REQUEST);
            String dtoJson = objectMapper.writeValueAsString(REQUEST_UNDER_REVIEW_DTO);
            mockMvc.perform(patch(
                                    SEND_LOAN_REQUEST_UNDER_REVIEW,
                                    REQUEST_UNDER_REVIEW_DTO.getRequestId().toString())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(dtoJson))
                    .andExpect(jsonPath("$.requestId")
                            .value(REQUEST_UNDER_REVIEW_DTO.getRequestId().toString()))
                    .andExpect(jsonPath("$.status").value(REQUEST_UNDER_REVIEW_DTO.getStatus()))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Заявка не найдена")
        void sendLoanRequestOnReview_ReturnStatusNotFound() throws Exception {
            loanRequestRepository.save(LOAN_REQUEST);
            String dtoJson = objectMapper.writeValueAsString(REQUEST_UNDER_REVIEW_DTO);
            mockMvc.perform(patch(
                                    SEND_LOAN_REQUEST_UNDER_REVIEW,
                                    UUID.randomUUID().toString())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(dtoJson))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Тесты для метода editLoanRequest")
    class EditLoanRequest {

        @Test
        @DisplayName("изменение заявки проходит успешно")
        void returnOk() throws Exception {
            LoanRequest loanRequest = addToDb();
            JSONObject editRequest = new JSONObject();
            editRequest.put("amount", new BigDecimal(15000000));
            editRequest.put("termMonths", 36);
            editRequest.put("purpose", "Рефинансирование");
            editRequest.put("pledge", "pledge");
            editRequest.put("comment", "comment");
            mockMvc.perform(put(
                                    "/api/v1.0/loanrequest-service/edit/{requestId}",
                                    loanRequest.getRequestId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(editRequest.toString()))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("заявка не найдена, ошибка 404")
        void returnNotFound() throws Exception {
            addToDb();
            JSONObject editRequest = new JSONObject();
            editRequest.put("amount", new BigDecimal(15000000));
            editRequest.put("termMonths", 36);
            editRequest.put("purpose", "purpose");
            editRequest.put("pledge", "pledge");
            editRequest.put("comment", "comment");
            mockMvc.perform(put("/api/v1.0/loanrequest-service/edit/{requestId}", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(editRequest.toString()))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message")
                            .value("Сервер не может найти данные согласно запросу"));
        }

        @Test
        @DisplayName("не передан параметр Amount, ошибка 400")
        void Amount_returnBadRequest() throws Exception {
            LoanRequest loanRequest = addToDb();
            JSONObject editRequest = new JSONObject();
            editRequest.put("termMonths", 36);
            editRequest.put("purpose", "purpose");
            editRequest.put("pledge", "pledge");
            editRequest.put("comment", "comment");
            mockMvc.perform(put(
                                    "/api/v1.0/loanrequest-service/edit/{requestId}",
                                    loanRequest.getRequestId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(editRequest.toString()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Ошибка валидации"));
        }

        @Test
        @DisplayName("не передан параметр termMonths, ошибка 400")
        void termMonths_returnBadRequest() throws Exception {
            LoanRequest loanRequest = addToDb();
            JSONObject editRequest = new JSONObject();
            editRequest.put("amount", new BigDecimal(880000));
            editRequest.put("purpose", "Исполнение контракта 223-ФЗ");
            editRequest.put("pledge", "pledge");
            editRequest.put("comment", "comment");
            mockMvc.perform(put(
                                    "/api/v1.0/loanrequest-service/edit/{requestId}",
                                    loanRequest.getRequestId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(editRequest.toString()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Ошибка валидации"));
        }

        @Test
        @DisplayName("не передан параметр purpose, ошибка 400")
        void purpose_returnBadRequest() throws Exception {
            LoanRequest loanRequest = addToDb();
            JSONObject editRequest = new JSONObject();
            editRequest.put("amount", new BigDecimal(880000));
            editRequest.put("termMonths", 36);
            editRequest.put("pledge", "pledge");
            editRequest.put("comment", "comment");
            mockMvc.perform(put(
                                    "/api/v1.0/loanrequest-service/edit/{requestId}",
                                    loanRequest.getRequestId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(editRequest.toString()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Ошибка валидации"));
        }

        @Test
        @DisplayName("не передан параметр pledge, ошибка 400")
        void pledge_returnBadRequest() throws Exception {
            LoanRequest loanRequest = addToDb();
            JSONObject editRequest = new JSONObject();
            editRequest.put("amount", new BigDecimal(15000000));
            editRequest.put("termMonths", 36);
            editRequest.put("purpose", "Исполнение контракта 223-ФЗ");
            editRequest.put("comment", "comment");

            mockMvc.perform(put(
                                    "/api/v1.0/loanrequest-service/edit/{requestId}",
                                    loanRequest.getRequestId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(editRequest.toString()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Ошибка валидации"));
        }

        @Test
        @DisplayName("не передан параметр comment, заявка изменена успешно")
        void NoComment_returnOk() throws Exception {
            LoanRequest loanRequest = addToDb();
            JSONObject editRequest = new JSONObject();
            editRequest.put("amount", new BigDecimal(15000000));
            editRequest.put("termMonths", 36);
            editRequest.put("purpose", "Исполнение контракта 223-ФЗ");
            editRequest.put("pledge", "pledge");

            mockMvc.perform(put(
                                    "/api/v1.0/loanrequest-service/edit/{requestId}",
                                    loanRequest.getRequestId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(editRequest.toString()))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Метод createLoanRequest(LoanRequestDto)")
    class CreateLoanRequest {

        @Test
        @DisplayName("Возвращает LoanRequest201Response когда LoanRequestDto валидный")
        void createLoanRequest_ReturnsCreateLoanRequest201Response_WhenLoanRequestDtoIsValid()
                throws Exception {
            // given
            LoanRequestDto loanRequestDto = LoanRequestDto.builder()
                    .clientId(UUID.fromString("00000000-0000-0000-0000-000000000001"))
                    .nameClient("ООО Астон-Софт")
                    .formOwnership("Общество с ограниченной ответственностью")
                    .innClient("0000000001")
                    .ogrnClient("0000000000001")
                    .okvedClient("00.01")
                    .termMonths(12)
                    .amount(1000000)
                    .purpose("Расширение бизнеса")
                    .pledge("Поручительство учредителей с общей долей 100% УК")
                    .comment("Готовность предоставления залогового обеспечения")
                    .managerId(UUID.fromString("00000000-0000-0000-0000-000000000001"))
                    .build();

            // when
            mockMvc.perform(post("/api/v1.0/loanrequest-service/loanrequest")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loanRequestDto)))
                    // then
                    .andExpect(status().isCreated())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").value("Заявка успешно создана"));
        }

        @Test
        @DisplayName("Возвращает сообщение об ошибке когда LoanRequestDto не валидный")
        void createLoanRequest_ReturnsErrorMessage_WhenLoanRequestDtoIsInvalid() throws Exception {
            // given
            LoanRequestDto loanRequestDto = LoanRequestDto.builder()
                    .clientId(UUID.fromString("00000000-0000-0000-0000-000000000001"))
                    .nameClient("ООО Астон-Софт")
                    .formOwnership("Общество с ограниченной ответственностью")
                    .innClient("0000000001")
                    .ogrnClient("00000000000001") // invalid value
                    .okvedClient("00.01")
                    .termMonths(12)
                    .amount(1000000)
                    .purpose("Расширение бизнеса")
                    .pledge("Поручительство учредителей с общей долей 100% УК")
                    .comment("Готовность предоставления залогового обеспечения")
                    .managerId(UUID.fromString("00000000-0000-0000-0000-000000000001"))
                    .build();

            // when
            mockMvc.perform(post("/api/v1.0/loanrequest-service/loanrequest")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loanRequestDto)))
                    // then
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").value("Ошибка валидации"));
        }
    }
}
