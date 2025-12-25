package aston.lab.orchestratorserver.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.orchestratorserver.dto.CreateDealDocumentsDto;
import aston.lab.orchestratorserver.dto.CreateDealDocumentsRequestDto;
import aston.lab.orchestratorserver.dto.GetRequestsFilterRequestDto;
import aston.lab.orchestratorserver.dto.GetRequestsResponseDto;
import aston.lab.orchestratorserver.dto.SubRequestAutofillDto;
import aston.lab.orchestratorserver.dto.UpdateStatusesDto;
import aston.lab.orchestratorserver.exception.DataNotFoundException;
import aston.lab.orchestratorserver.exception.FilteredDataNotFoundException;
import aston.lab.orchestratorserver.it.AbstractIntegrationTest;
import aston.lab.orchestratorserver.service.impl.ProcessingServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

public class ProcessingControllerTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private ProcessingServiceImpl processingServiceMock;

    @MockitoBean
    private ProcessingServiceImpl processingService;

    @InjectMocks
    private ProcessingController processingController;

    @Autowired
    private ObjectMapper objectMapper;

    private static final UUID REQUEST_ID = UUID.randomUUID();
    private static final UUID DEAL_ID = UUID.randomUUID();

    @Nested
    @DisplayName("Получение данных для создания дочерней заявки")
    class GetSubrequestAutofillData {

        String requestId = "123e4567-e89b-12d3-a456-426614174000";

        @Test
        void testGetSubrequestAutofillDataSuccess() {

            SubRequestAutofillDto autofillData = SubRequestAutofillDto.builder()
                    .nameClient("Client Name")
                    .innClient("1234567890")
                    .build();
            when(processingServiceMock.getAutofillData(anyString())).thenReturn(autofillData);

            ResponseEntity<SubRequestAutofillDto> response =
                    processingController.getSubrequestAutofillData(requestId);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(autofillData, response.getBody());
        }

        @Test
        @DisplayName("404 когда данные не найдены")
        void testGetSubrequestAutofillDataNotFound() {
            when(processingServiceMock.getAutofillData(anyString()))
                    .thenThrow(DataNotFoundException.class);

            assertThrows(
                    DataNotFoundException.class,
                    () -> processingController.getSubrequestAutofillData(requestId));
        }
    }

    @Nested
    @DisplayName("Тесты для метода контроллера updateStatuses")
    class UpdateStatuses {

        static final String URL = "/api/v1.0/orchestrator/change-statuses";

        static final UpdateStatusesDto VALID_UPDATE_STATUSES_DTO = UpdateStatusesDto.builder()
                .loanRequestId(List.of(UUID.randomUUID(), UUID.randomUUID()))
                .status("REJECTED_BY_BANK_INITIATIVE")
                .build();

        static final UpdateStatusesDto INVALID_LOAN_REQUEST_ID_UPDATE_STATUSES_DTO =
                UpdateStatusesDto.builder()
                        .loanRequestId(List.of())
                        .status("REJECTED_BY_BANK_INITIATIVE")
                        .build();

        static final UpdateStatusesDto INVALID_STATUS_UPDATE_STATUSES_DTO =
                UpdateStatusesDto.builder()
                        .loanRequestId(List.of(UUID.randomUUID(), UUID.randomUUID()))
                        .status(null)
                        .build();

        @Test
        @DisplayName("Успешный запрос 200 при наличии всех обязательных параметров")
        void updateStatuses_ShouldReturnOk_WhenRequestIsValid() throws Exception {
            when(processingService.updateLoanRequestStatuses(VALID_UPDATE_STATUSES_DTO))
                    .thenReturn(ResponseEntity.ok().build());

            mockMvc.perform(patch(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(VALID_UPDATE_STATUSES_DTO)))
                    .andExpect(status().isOk());

            verify(processingService, times(1))
                    .updateLoanRequestStatuses(VALID_UPDATE_STATUSES_DTO);
        }

        @Test
        @DisplayName(
                "Ошибка 400 при попытке выполнения запроса c невалидным параметром loanRequestId")
        void updateStatuses_shouldReturnBadRequest_whenInvalidLoanRequestId() throws Exception {
            when(processingService.updateLoanRequestStatuses(
                            INVALID_LOAN_REQUEST_ID_UPDATE_STATUSES_DTO))
                    .thenReturn(ResponseEntity.badRequest().build());
            mockMvc.perform(patch(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    INVALID_LOAN_REQUEST_ID_UPDATE_STATUSES_DTO)))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").value("Ошибка валидации"));
        }

        @Test
        @DisplayName("Ошибка 400 при попытке выполнения запроса c невалидным параметром status")
        void updateStatuses_shouldReturnBadRequest_whenInvalidStatus() throws Exception {
            when(processingService.updateLoanRequestStatuses(INVALID_STATUS_UPDATE_STATUSES_DTO))
                    .thenReturn(ResponseEntity.badRequest().build());
            mockMvc.perform(patch(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    INVALID_STATUS_UPDATE_STATUSES_DTO)))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").value("Ошибка валидации"));
        }
    }

    @Nested
    @DisplayName(
            "EP 4.14 Получение информации о заявках клиента с фильтрацией и пагинацией списка заявок")
    class GetRequestsWithFilterAndPagination {
        static final String URL = "/api/v1.0/orchestrator/requests";

        static final GetRequestsResponseDto responseDto = GetRequestsResponseDto.builder()
                .loanRequestData(Collections.emptyList())
                .totalItems(25)
                .totalPages(2)
                .page(1)
                .pageSize(20)
                .build();

        static final String[] queryParams = {
            "?mainRequestId=111000001000" + "&nameClient=ООО «ИТекстиль»"
                    + "&innClient=1234567890"
                    + "&amount=50000000"
                    + "&termMonths=24"
                    + "&purposeId=1"
                    + "&statusId=1"
                    + "&createDateFrom=2004-10-19"
                    + "&createDateTo=2004-10-20"
                    + "&page=1"
                    + "&pageSize=20",
            "?termMonths=24" + "&amount=50000000.00"
                    + "&purposeId=1"
                    + "&createDateFrom=2004-10-19",
            "?&page=1" + "&pageSize=40",
            ""
        };

        static Stream<String> queryParamsProvider() {
            return Stream.of(queryParams);
        }

        @ParameterizedTest
        @MethodSource("queryParamsProvider")
        @DisplayName(
                "Успешное выполнение запроса с полным, частичным и пустым списком параметров фильтрации")
        void GetRequestsWithFilterAndPagination_ShouldReturnOk_WhenRequestIsValid(
                String queryParams) throws Exception {
            when(processingService.getRequestsWithFilterAndPagination(
                            any(GetRequestsFilterRequestDto.class)))
                    .thenReturn(responseDto);

            mockMvc.perform(get(URL + queryParams).contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(result -> {
                        assertEquals(
                                result.getResponse().getContentAsString(),
                                objectMapper.writeValueAsString(responseDto));
                    });

            verify(processingService)
                    .getRequestsWithFilterAndPagination(any(GetRequestsFilterRequestDto.class));
        }

        @ParameterizedTest
        @MethodSource("queryParamsProvider")
        @DisplayName(
                "Проверка искючения при отстуствии данных по заданным фильтрам - 204 NoContent")
        void GetRequestsWithFilterAndPagination_shouldReturnNoContent_whenNoContent(
                String queryParams) throws Exception {
            when(processingService.getRequestsWithFilterAndPagination(
                            any(GetRequestsFilterRequestDto.class)))
                    .thenThrow(FilteredDataNotFoundException.class);

            mockMvc.perform(get(URL + queryParams).contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNoContent());
        }

        @ParameterizedTest
        @ValueSource(
                strings = {
                    "?pageSize=-1",
                    "?pageSize=0",
                    "?pageSize=invalidPageSizeValue",
                    "?pageSize=61",
                    "?page=-1",
                    "?page=0",
                    "?page=invalidPageValue"
                })
        @DisplayName("Ошибка валидации параметров пагинации - 400 BadRequest")
        void GetRequestsWithFilterAndPagination_shouldReturn400_whenInvalidParams(
                String queryParams) throws Exception {
            mockMvc.perform(get(URL + queryParams).contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }

        @ParameterizedTest
        @MethodSource("queryParamsProvider")
        @DisplayName("Внутренняя ошибка сервера - 500 InternalServerError")
        void GetRequestsWithFilterAndPagination_shouldReturn500_whenInternalServerError(
                String queryParams) throws Exception {
            when(processingService.getRequestsWithFilterAndPagination(
                            any(GetRequestsFilterRequestDto.class)))
                    .thenThrow(FeignException.InternalServerError.class);
            mockMvc.perform(get(URL + queryParams).contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError());
        }
    }

    @Nested
    @DisplayName("Тесты формирования и просмотра документов о сделке")
    class CreateDealDocumentsTest {

        static final String URL = "/api/v1.0/orchestrator/documents/create";

        private final List<String> documentTemplates = List.of(
                "Банк EVERGREEN, именуемый в дальнейшем «Банк»...",
                "Содержимое вторго шаблона...",
                "Содержимое третьего шаблона...");

        @Test
        @DisplayName("Успешный HTTP запрос на создание документов")
        void shouldReturnOkWhenRequestIsValid() throws Exception {
            CreateDealDocumentsRequestDto requestDto = new CreateDealDocumentsRequestDto();
            requestDto.setDealId(DEAL_ID);

            CreateDealDocumentsDto responseDto = CreateDealDocumentsDto.builder()
                    .content(documentTemplates)
                    .createDate(OffsetDateTime.now())
                    .creditNumber("EVG-0101-0001-001")
                    .termTranche(12)
                    .curAccId("40702810700035964668")
                    .clientId(UUID.randomUUID())
                    .bic("044525225")
                    .swiftCode("EVGRRUMS")
                    .loanRequestId(UUID.randomUUID())
                    .approvedAmount(10000000.00)
                    .approvedTermMonths(12)
                    .approvedRate(13.00)
                    .takenAmount(BigDecimal.valueOf(10000000.00))
                    .description("Пополнение оборотных средств")
                    .build();

            when(processingService.createDealDocuments(REQUEST_ID, requestDto))
                    .thenReturn(responseDto);

            mockMvc.perform(post(URL)
                            .header("requestId", REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestDto)))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(result -> {
                        String response = result.getResponse().getContentAsString();
                        String expectedResponse = objectMapper.writeValueAsString(responseDto);
                        assertEquals(expectedResponse, response);
                    });

            verify(processingService).createDealDocuments(REQUEST_ID, requestDto);
        }

        @Test
        @DisplayName("Ошибка при отсутствии dealId в теле запроса")
        void shouldReturnBadRequestWhenMissingDealId() throws Exception {
            CreateDealDocumentsRequestDto requestDto = new CreateDealDocumentsRequestDto();
            mockMvc.perform(post(URL)
                            .header("requestId", REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestDto)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Ошибка сервиса при обработке запроса")
        void shouldReturnInternalErrorWhenServiceFails() throws Exception {
            CreateDealDocumentsRequestDto requestDto = new CreateDealDocumentsRequestDto();
            requestDto.setDealId(DEAL_ID);

            when(processingService.createDealDocuments(REQUEST_ID, requestDto))
                    .thenThrow(new RuntimeException("Internal error"));

            mockMvc.perform(post(URL)
                            .header("requestId", REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestDto)))
                    .andExpect(status().isInternalServerError());
        }
    }
}
