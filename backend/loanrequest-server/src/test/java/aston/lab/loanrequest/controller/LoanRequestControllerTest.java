package aston.lab.loanrequest.controller;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.loanrequest.dto.EditRequestDto;
import aston.lab.loanrequest.dto.EditResponseDto;
import aston.lab.loanrequest.dto.LoanRequestDto;
import aston.lab.loanrequest.dto.LoanRequestInfoResponseDto;
import aston.lab.loanrequest.dto.LoanRequestMessageInfoResponseDto;
import aston.lab.loanrequest.dto.MessageResponseDto;
import aston.lab.loanrequest.dto.SubRequestItemResponseDto;
import aston.lab.loanrequest.dto.SubRequestsResponseDto;
import aston.lab.loanrequest.dto.UpdateLoanRequestStatusRequestDto;
import aston.lab.loanrequest.dto.UpdateStatusesRequestDto;
import aston.lab.loanrequest.dto.UpdatedLoanRequestResponseDto;
import aston.lab.loanrequest.exception.InternalServerErrorException;
import aston.lab.loanrequest.exception.LoanRequestStatusChangeException;
import aston.lab.loanrequest.exception.RequestNotFoundException;
import aston.lab.loanrequest.integration.kafka.KafkaProducerService;
import aston.lab.loanrequest.service.LoanRequestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = LoanRequestController.class)
class LoanRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoanRequestService loanRequestService;

    @MockitoBean
    private KafkaProducerService kafkaProducerService;

    @Autowired
    private ObjectMapper objectMapper;

    private LoanRequestDto validLoanRequestDto;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();

        validLoanRequestDto = LoanRequestDto.builder()
                .amount(1500000)
                .termMonths(20)
                .purpose("Пополнение оборотных средств")
                .pledge("Поручительство учредителей с общей долей 100% УК")
                .clientId(UUID.randomUUID())
                .nameClient("ООО ИТехнологии")
                .formOwnership("Общество с ограниченной ответственностью")
                .innClient("1234567890")
                .ogrnClient("1234567890123")
                .okvedClient("okvedClient")
                .managerId(UUID.randomUUID())
                .build();
    }

    @Test
    @DisplayName("Тест для успешного создания заявки")
    void createCreditRequest_ShouldReturnCreated_WhenRequestIsValid() throws Exception {
        mockMvc.perform(
                        post("/api/v1.0/loanrequest-service/loanrequest") // URL запроса
                                .contentType(MediaType.APPLICATION_JSON) // Указываем тип контента
                                .content(objectMapper.writeValueAsString(
                                        validLoanRequestDto))) // Тело запроса
                .andExpect(status().isCreated()) // Ожидаем статус 201 CREATED
                .andExpect(jsonPath("$.message")
                        .value("Заявка успешно создана")); // Проверяем тело ответа

        verify(loanRequestService, times(1)).createLoanRequest(any(LoanRequestDto.class));
    }

    @Test
    @DisplayName("Тест для невалидного запроса")
    void createCreditRequest_ShouldReturnBadRequest_WhenRequestIsInvalid() throws Exception {
        validLoanRequestDto.setTermMonths(55);

        mockMvc.perform(post("/api/v1.0/loanrequest-service/loanrequest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validLoanRequestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ошибка валидации"));

        verify(loanRequestService, never()).createLoanRequest(any());
    }

    @Test
    @DisplayName("Тест для обработки исключений")
    void createCreditRequest_ShouldReturnInternalServerError_WhenServiceThrowsException()
            throws Exception {
        doThrow(new InternalServerErrorException("Внутренняя ошибка сервера"))
                .when(loanRequestService)
                .createLoanRequest(validLoanRequestDto);

        mockMvc.perform(post("/api/v1.0/loanrequest-service/loanrequest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validLoanRequestDto)))
                .andExpect(status().is5xxServerError())
                .andExpect(jsonPath("$.message").value("Внутренняя ошибка сервера"));

        verify(loanRequestService, times(1)).createLoanRequest(validLoanRequestDto);
    }

    @Nested
    @DisplayName("Тесты для метода changeStatusesForLoanRequests")
    class ChangeStatusesForLoanRequests {

        @Test
        @DisplayName("Запрос без обязательного параметра loanRequestId(400-BadRequest)")
        void testChangeStatusesWithoutLoanRequestId() throws Exception {
            UpdateStatusesRequestDto request =
                    UpdateStatusesRequestDto.builder().status("APPROVED").build();
            mockMvc.perform(patch("/api/v1.0/loanrequest-service/change-statuses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Запрос без обязательного параметра status(400-BadRequest)")
        void testChangeStatusesWithoutStatus() throws Exception {
            UpdateStatusesRequestDto request = UpdateStatusesRequestDto.builder()
                    .loanRequestId(List.of(UUID.randomUUID(), UUID.randomUUID()))
                    .build();
            mockMvc.perform(patch("/api/v1.0/loanrequest-service/change-statuses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Запрос с невалидным форматом loanRequestId(400-BadRequest)")
        void testChangeStatusesWithInvalidLoanRequestId() throws Exception {
            String invalidJson =
                    """
                    {
                        "loanRequestId": ["invalid-uuid"],
                        "status": "APPROVED"
                    }
                    """;
            mockMvc.perform(patch("/api/v1.0/loanrequest-service/change-statuses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Успешный запрос(200-OK)")
        void testChangeStatusesOk() throws Exception {
            UpdateStatusesRequestDto request = UpdateStatusesRequestDto.builder()
                    .status("APPROVED")
                    .loanRequestId(List.of(UUID.randomUUID(), UUID.randomUUID()))
                    .build();
            doNothing().when(loanRequestService).changeLoanRequestStatuses(any());
            mockMvc.perform(patch("/api/v1.0/loanrequest-service/change-statuses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().is2xxSuccessful());
        }

        @Test
        @DisplayName("Запрос с NotFound(404-OK)")
        void testChangeStatusesNotFound() throws Exception {
            UpdateStatusesRequestDto request = UpdateStatusesRequestDto.builder()
                    .status("APPROVED")
                    .loanRequestId(List.of(UUID.randomUUID(), UUID.randomUUID()))
                    .build();
            doThrow(RequestNotFoundException.class)
                    .when(loanRequestService)
                    .changeLoanRequestStatuses(any());
            mockMvc.perform(patch("/api/v1.0/loanrequest-service/change-statuses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
            verify(loanRequestService).changeLoanRequestStatuses(any());
        }

        @Test
        @DisplayName("Запрос c ServerError(500-InternalServerError)")
        void testChangeStatusesInternalServerError() throws Exception {
            UpdateStatusesRequestDto request = UpdateStatusesRequestDto.builder()
                    .status("APPROVED")
                    .loanRequestId(List.of(UUID.randomUUID(), UUID.randomUUID()))
                    .build();
            doThrow(RuntimeException.class)
                    .when(loanRequestService)
                    .changeLoanRequestStatuses(any());
            mockMvc.perform(patch("/api/v1.0/loanrequest-service/change-statuses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().is5xxServerError());
            verify(loanRequestService).changeLoanRequestStatuses(any());
        }
    }

    @Nested
    @DisplayName("Тесты для метода changeRequestStatusToDeleted")
    class changeRequestStatusToDeleted {

        static final String URL = "/api/v1.0/loanrequest-service/{request_id}";

        static final UUID REQUEST_ID = UUID.randomUUID();

        static final MessageResponseDto RESPONSE_DTO =
                new MessageResponseDto("Статус заявки успешно изменен");

        @Test
        @DisplayName("Успешное изменение статуса на DELETED для существующей заявки")
        void shouldReturnOk_whenValidRequest() throws Exception {
            when(loanRequestService.changeRequestStatusOnDeleted(REQUEST_ID))
                    .thenReturn(RESPONSE_DTO);

            mockMvc.perform(patch(URL, REQUEST_ID))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").value("Статус заявки успешно изменен"));
        }

        @Test
        @DisplayName("Ошибка 400 при попытке изменить заявку не в статусе DRAFT")
        void shouldReturnBadRequest_whenRequestNotInDraftStatus() throws Exception {
            when(loanRequestService.changeRequestStatusOnDeleted(REQUEST_ID))
                    .thenThrow(new LoanRequestStatusChangeException("Некорректный запрос"));

            mockMvc.perform(patch(URL, REQUEST_ID)).andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Ошибка 400 при невалидном UUID в запросе")
        void shouldReturnBadRequest_whenInvalidUUID() throws Exception {
            mockMvc.perform(patch(URL, "invalid-uuid")).andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Ошибка 404 при попытке изменить несуществующую заявку")
        void shouldReturnNotFound_whenRequestNotFound() throws Exception {
            when(loanRequestService.changeRequestStatusOnDeleted(REQUEST_ID))
                    .thenThrow(new RequestNotFoundException("Заявка не найдена"));

            mockMvc.perform(patch(URL, REQUEST_ID))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Заявка не найдена"));
        }

        @Test
        @DisplayName("Ошибка 500 при внутренней ошибке сервера")
        void shouldReturnIternalError_whenServerError() throws Exception {
            when(loanRequestService.changeRequestStatusOnDeleted(REQUEST_ID))
                    .thenThrow(new RuntimeException("Internal error"));

            mockMvc.perform(patch(URL, REQUEST_ID)).andExpect(status().isInternalServerError());
        }
    }

    @Nested
    @DisplayName("Тесты для метода editLoanRequest")
    class EditLoanRequest {

        private static final UUID REQUEST_ID = UUID.randomUUID();

        private static final String URL_EDIT = "/api/v1.0/loanrequest-service/edit/{requestId}";

        private static final EditResponseDto EDIT_RESPONSE_DTO = EditResponseDto.builder()
                .message("Loan request updated successfully.")
                .updatedData(UpdatedLoanRequestResponseDto.builder().build())
                .build();
        private static final EditRequestDto VALID_FULL_REQUEST = EditRequestDto.builder()
                .amount(BigDecimal.valueOf(10000000))
                .pledge("Поручительство учредителей с общей долей 100% УК")
                .purpose("Покупка оборудования")
                .termMonths(24)
                .comment("comment")
                .build();

        @Test
        @DisplayName("Успешное изменение(200-OK)")
        void testEditLoanRequestOk() throws Exception {
            when(loanRequestService.editRequest(REQUEST_ID, VALID_FULL_REQUEST))
                    .thenReturn(EDIT_RESPONSE_DTO);
            mockMvc.perform(put(URL_EDIT, REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(VALID_FULL_REQUEST)))
                    .andExpect(status().isOk())
                    .andExpect(content().json(objectMapper.writeValueAsString(EDIT_RESPONSE_DTO)));
        }

        @Test
        @DisplayName("Успешное изменение(200-OK) без необязательного параметра Comment")
        void testEditLoanRequestOkWithoutComment() throws Exception {
            EditRequestDto request = EditRequestDto.builder()
                    .amount(BigDecimal.valueOf(10000000))
                    .pledge("Поручительство учредителей с общей долей 100% УК")
                    .purpose("Покупка оборудования")
                    .termMonths(24)
                    .build();
            when(loanRequestService.editRequest(REQUEST_ID, request)).thenReturn(EDIT_RESPONSE_DTO);
            mockMvc.perform(put(URL_EDIT, REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(content().json(objectMapper.writeValueAsString(EDIT_RESPONSE_DTO)));
        }

        @Test
        @DisplayName("Запрос без обязательного параметра amount (400-BadRequest)")
        void testEditLoanRequestWithoutAmount() throws Exception {
            EditRequestDto request = EditRequestDto.builder()
                    .pledge("Поручительство учредителей с общей долей 100% УК")
                    .purpose("Покупка оборудования")
                    .termMonths(24)
                    .comment("comment")
                    .build();
            when(loanRequestService.editRequest(REQUEST_ID, request)).thenReturn(EDIT_RESPONSE_DTO);
            mockMvc.perform(put(URL_EDIT, REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Запрос c невалидным параметром amount (400-BadRequest)")
        void testEditLoanRequestInvalidAmount() throws Exception {
            EditRequestDto request = EditRequestDto.builder()
                    .amount(BigDecimal.valueOf(10))
                    .pledge("Поручительство учредителей с общей долей 100% УК")
                    .purpose("Покупка оборудования")
                    .termMonths(24)
                    .comment("comment")
                    .build();
            when(loanRequestService.editRequest(REQUEST_ID, request)).thenReturn(EDIT_RESPONSE_DTO);
            mockMvc.perform(put(URL_EDIT, REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Запрос без обязательного параметра pledge (400-BadRequest)")
        void testEditLoanRequestWithoutPledge() throws Exception {
            EditRequestDto request = EditRequestDto.builder()
                    .amount(BigDecimal.valueOf(10000000))
                    .purpose("Покупка оборудования")
                    .termMonths(24)
                    .comment("comment")
                    .build();
            when(loanRequestService.editRequest(REQUEST_ID, request)).thenReturn(EDIT_RESPONSE_DTO);
            mockMvc.perform(put(URL_EDIT, REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Запрос без обязательного параметра purpose (400-BadRequest)")
        void testEditLoanRequestWithoutPurpose() throws Exception {
            EditRequestDto request = EditRequestDto.builder()
                    .amount(BigDecimal.valueOf(10000000))
                    .pledge("Поручительство учредителей с общей долей 100% УК")
                    .termMonths(24)
                    .comment("comment")
                    .build();
            when(loanRequestService.editRequest(REQUEST_ID, request)).thenReturn(EDIT_RESPONSE_DTO);
            mockMvc.perform(put(URL_EDIT, REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Запрос без обязательного параметра termMonths (400-BadRequest)")
        void testEditLoanRequestWithoutTermMonths() throws Exception {
            EditRequestDto request = EditRequestDto.builder()
                    .amount(BigDecimal.valueOf(10000000))
                    .pledge("Поручительство учредителей с общей долей 100% УК")
                    .purpose("Покупка оборудования")
                    .comment("comment")
                    .build();
            when(loanRequestService.editRequest(REQUEST_ID, request)).thenReturn(EDIT_RESPONSE_DTO);
            mockMvc.perform(put(URL_EDIT, REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Запрос с невалидным параметром termMonths (400-BadRequest)")
        void testEditLoanRequestWithInvalidTermMonths() throws Exception {
            EditRequestDto request = EditRequestDto.builder()
                    .amount(BigDecimal.valueOf(10000000))
                    .pledge("Поручительство учредителей с общей долей 100% УК")
                    .purpose("Покупка оборудования")
                    .termMonths(2)
                    .comment("comment")
                    .build();
            when(loanRequestService.editRequest(REQUEST_ID, request)).thenReturn(EDIT_RESPONSE_DTO);
            mockMvc.perform(put(URL_EDIT, REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Запрос с невалидным форматом loanRequestId (400-BadRequest)")
        void testEditLoanRequestWithInvalidLoanRequestId() throws Exception {
            mockMvc.perform(put(URL_EDIT, "invalid-uuid")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(VALID_FULL_REQUEST)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Запрос с NotFound(404-NotFound)")
        void testEditLoanRequestWithNotFoundError() throws Exception {
            doThrow(RequestNotFoundException.class)
                    .when(loanRequestService)
                    .editRequest(REQUEST_ID, VALID_FULL_REQUEST);
            mockMvc.perform(put(URL_EDIT, REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(VALID_FULL_REQUEST)))
                    .andExpect(status().isNotFound());
            verify(loanRequestService).editRequest(REQUEST_ID, VALID_FULL_REQUEST);
        }

        @Test
        @DisplayName("Ошибка на стороне сервера (500-InternalServerError)")
        void testEditLoanRequestWithInternalServerError() throws Exception {
            doThrow(InternalServerErrorException.class)
                    .when(loanRequestService)
                    .editRequest(REQUEST_ID, VALID_FULL_REQUEST);
            mockMvc.perform(put(URL_EDIT, REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(VALID_FULL_REQUEST)))
                    .andExpect(status().isInternalServerError());
            verify(loanRequestService).editRequest(REQUEST_ID, VALID_FULL_REQUEST);
        }
    }

    @Nested
    @DisplayName("Тесты для метода getLoanRequest")
    class GetLoanRequest {

        static final String URL = "/api/v1.0/loanrequest-service/search/{requestId}";

        static final UUID REQUEST_ID = UUID.randomUUID();

        static final LoanRequestInfoResponseDto RESPONSE = LoanRequestInfoResponseDto.builder()
                .nameClient("ООО 'ИТехнологии'")
                .innClient("1234567890")
                .ogrnClient("1234567890123")
                .formOwnership("Общество с ограниченной ответственностью")
                .okvedClient("62.01")
                .build();

        @Test
        @DisplayName("Успешное получение информации о заявке на кредит")
        void getLoanRequest_ShouldReturnOk_WhenRequestIsValid() throws Exception {
            when(loanRequestService.getLoanRequestInfoById(REQUEST_ID)).thenReturn(RESPONSE);

            mockMvc.perform(get(URL, REQUEST_ID).contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.nameClient").value("ООО 'ИТехнологии'"))
                    .andExpect(jsonPath("$.innClient").value("1234567890"))
                    .andExpect(jsonPath("$.ogrnClient").value("1234567890123"))
                    .andExpect(jsonPath("$.formOwnership")
                            .value("Общество с ограниченной ответственностью"))
                    .andExpect(jsonPath("$.okvedClient").value("62.01"));

            verify(loanRequestService, times(1)).getLoanRequestInfoById(REQUEST_ID);
        }

        @Test
        @DisplayName("Ошибка 400 при попытке выполнения запроса с невалидным параметром requestId")
        void shouldReturnBadRequest_whenInvalidRequestId() throws Exception {
            mockMvc.perform(get(URL, "invalid requestId"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @Test
        @DisplayName("Ошибка 404 при попытке получения информации о заявке на кредит.")
        void shouldReturnNotFound_whenRequestNotFound() throws Exception {
            when(loanRequestService.getLoanRequestInfoById(REQUEST_ID))
                    .thenThrow(new RequestNotFoundException(
                            "Сервер не может найти данные согласно запросу."));
            mockMvc.perform(get(URL, REQUEST_ID))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message")
                            .value("Сервер не может найти данные согласно запросу."));

            verify(loanRequestService, times(1)).getLoanRequestInfoById(REQUEST_ID);
        }

        @Test
        @DisplayName("Ошибка 500 при попытке получения информации о заявке на кредит.")
        void shouldReturnInternalServerError_whenInternalServerError() throws Exception {
            when(loanRequestService.getLoanRequestInfoById(REQUEST_ID))
                    .thenThrow(new InternalServerErrorException(
                            "Ошибка сервера. Повторите попытку позже"));

            mockMvc.perform(get(URL, REQUEST_ID))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(
                            jsonPath("$.message").value("Ошибка сервера. Повторите попытку позже"));

            verify(loanRequestService, times(1)).getLoanRequestInfoById(REQUEST_ID);
        }
    }

    @Nested
    @DisplayName("Тесты для метода updateLoanRequestStatusByOrchestrator")
    class UpdateLoanRequestStatusByOrchestrator {

        private static final String URL_UPDATE = "/api/v1.0/loanrequest-service/status/update";

        private static final UUID REQUEST_ID = UUID.randomUUID();

        private static UpdateLoanRequestStatusRequestDto toDTO(String status) {
            return UpdateLoanRequestStatusRequestDto.builder()
                    .loanRequestId(REQUEST_ID)
                    .decisionStatus(
                            UpdateLoanRequestStatusRequestDto.DecisionStatusEnum.fromValue(status))
                    .build();
        }

        @ParameterizedTest
        @ValueSource(
                strings = {
                    "APPROVED",
                    "REJECTED_BY_BANK_INITIATIVE",
                    "PRELIMINARY_APPROVED",
                })
        @DisplayName("Успешное изменение статуса на валидные значения(200 ОК)")
        void updateStatus_OK(String status) throws Exception {
            when(loanRequestService.updateStatusByOrchestrator(any()))
                    .thenReturn(MessageResponseDto.builder()
                            .message("Статус заявки успешно изменен")
                            .build());
            mockMvc.perform(post(URL_UPDATE)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(toDTO(status))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("Статус заявки успешно изменен"));
            verify(loanRequestService).updateStatusByOrchestrator(any());
        }

        @Test
        @DisplayName("Изменение статуса на невалидный статус (400 Bad Request)")
        void updateStatus_withInvalidStatus() throws Exception {
            String requestBody = String.format(
                    "{\"loanRequestId\" : \"%s\", " + "\"decisionStatus\": \"%s\"}",
                    REQUEST_ID, "invalid");
            mockMvc.perform(post(URL_UPDATE)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
            verify(loanRequestService, never()).updateStatusByOrchestrator(any());
        }

        @Test
        @DisplayName("Невалидный loanRequestId (400 Bad Request)")
        void updateStatus_withInvalidRequestId() throws Exception {
            String requestBody = String.format(
                    "{\"loanRequestId\" : \"%s\", " + "\"decisionStatus\": \"%s\"}",
                    "Invalid", "Approved");
            mockMvc.perform(post(URL_UPDATE)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
            verify(loanRequestService, never()).updateStatusByOrchestrator(any());
        }

        @Test
        @DisplayName("Заявка не найдена в БД (404 Not Found)")
        void updateStatus_NotFound() throws Exception {
            when(loanRequestService.updateStatusByOrchestrator(any()))
                    .thenThrow(new RequestNotFoundException("Заявка" + " не найдена."));
            mockMvc.perform(post(URL_UPDATE)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(toDTO("APPROVED"))))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Заявка не найдена."));
            verify(loanRequestService).updateStatusByOrchestrator(any());
        }

        @Test
        @DisplayName("Ошибка сервера (500 Internal Server Error)")
        void updateStatus_InternalServerError() throws Exception {
            when(loanRequestService.updateStatusByOrchestrator(any()))
                    .thenThrow(new InternalServerErrorException(
                            "Ошибка сервера. Повторите попытку запроса позже"));
            mockMvc.perform(post(URL_UPDATE)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(toDTO("APPROVED"))))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.message")
                            .value("Ошибка сервера. Повторите попытку запроса позже"));
            verify(loanRequestService).updateStatusByOrchestrator(any());
        }
    }

    @Nested
    @DisplayName("проверка метода getLoanRequestMessageInfo по сбору информации для кафки")
    class getLoanRequestMessageInfo {

        @Test
        @DisplayName("Успешный вывод информации")
        void shouldReturnLoanRequestInfoWhenExists() throws Exception {
            UUID loanRequestId = UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d1");
            List<UUID> requestIds = List.of(loanRequestId);

            LoanRequestMessageInfoResponseDto responseDto = new LoanRequestMessageInfoResponseDto();
            responseDto.setRequestId(loanRequestId);
            responseDto.setMainRequestId(111000001000L);
            responseDto.setClientId(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"));
            responseDto.setNameClient("ООО 'ИТехнологии'");
            responseDto.setStatus(LoanRequestMessageInfoResponseDto.StatusEnum.APPROVED);

            when(loanRequestService.getLoanRequestMessageInfoById(any(UUID.class)))
                    .thenReturn(responseDto);

            mockMvc.perform(post("/api/v1.0/loanrequest-service/request_data_message")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestIds)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].requestId").value(loanRequestId.toString()))
                    .andExpect(jsonPath("$[0].status").value("APPROVED"));
        }
    }

    @Nested
    @DisplayName("Тесты для метода getSubRequests(отображение дочерних заявок)")
    class GetSubRequestsControllerTest {

        @Mock
        private LoanRequestService loanRequestService;

        @InjectMocks
        private LoanRequestController loanRequestController;

        @Test
        @DisplayName("Получение дочерних заявок - должен вернуть ответ сервиса")
        void getSubRequests_ShouldReturnServiceResponse() {
            UUID requestId = UUID.randomUUID();
            SubRequestsResponseDto expectedResponse = new SubRequestsResponseDto(
                    requestId.toString(),
                    List.of(new SubRequestItemResponseDto(), new SubRequestItemResponseDto()));

            when(loanRequestService.getSubRequests(requestId)).thenReturn(expectedResponse);

            ResponseEntity<SubRequestsResponseDto> result =
                    loanRequestController.getSubRequests(requestId);

            Assertions.assertNotNull(result);
            Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
            Assertions.assertEquals(expectedResponse, result.getBody());
            verify(loanRequestService, times(1)).getSubRequests(requestId);
        }

        @Test
        @DisplayName("Получение дочерних заявок - должен бросить исключение при отсутствии заявки")
        void getSubRequests_WhenServiceThrowsException_ShouldPropagateException() {
            UUID requestId = UUID.randomUUID();
            when(loanRequestService.getSubRequests(requestId))
                    .thenThrow(new RequestNotFoundException("Заявка не найдена"));

            Assertions.assertThrows(
                    RequestNotFoundException.class,
                    () -> loanRequestController.getSubRequests(requestId));

            verify(loanRequestService, times(1)).getSubRequests(requestId);
        }
    }
}
