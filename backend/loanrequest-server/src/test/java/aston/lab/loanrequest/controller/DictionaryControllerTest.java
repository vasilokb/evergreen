package aston.lab.loanrequest.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.loanrequest.dto.LoanStatusDto;
import aston.lab.loanrequest.dto.PledgeDto;
import aston.lab.loanrequest.dto.PurposeDto;
import aston.lab.loanrequest.service.LoanPledgeService;
import aston.lab.loanrequest.service.LoanPurposeService;
import aston.lab.loanrequest.service.LoanStatusService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = DictionaryController.class)
class DictionaryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private LoanStatusService loanStatusService;

    @MockitoBean
    private LoanPledgeService loanPledgeService;

    @MockitoBean
    private LoanPurposeService loanPurposeService;

    @Nested
    @DisplayName("Тест метода getStatuses")
    class GetStatuses {

        static final String LOAN_REQUEST_DICTIONARY_STATUSES_URL =
                "/api/v1.0/loanrequest-service/statuses";

        static final Integer STATUS_ID = 1;

        @Test
        @DisplayName("Успешное получение справочника статусов")
        void returnListAllLoanStatusDto_whenRequestOk() throws Exception {
            List<LoanStatusDto> expectedListDto = List.of(
                    new LoanStatusDto(1, "DRAFT", "Черновик"),
                    new LoanStatusDto(2, "APPROVED", "Одобрено"));

            when(loanStatusService.getAllStatuses()).thenReturn(expectedListDto);

            String responseJson = mockMvc.perform(get(LOAN_REQUEST_DICTIONARY_STATUSES_URL))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            List<LoanStatusDto> actualListDto =
                    objectMapper.readValue(responseJson, new TypeReference<>() {});

            assertThat(actualListDto).hasSize(2).containsAll(expectedListDto);
            verify(loanStatusService, times(1)).getAllStatuses();
        }

        @Test
        @DisplayName("Получение LoanStatusDto isOk")
        void returnLoanStatusDto_shouldReturnSingleStatus() throws Exception {
            LoanStatusDto expectedDto = new LoanStatusDto(1, "DRAFT", "Черновик");

            when(loanStatusService.getStatusById(STATUS_ID)).thenReturn(Optional.of(expectedDto));

            String responseJson = mockMvc.perform(get(LOAN_REQUEST_DICTIONARY_STATUSES_URL)
                            .param("statusId", String.valueOf(STATUS_ID)))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            List<LoanStatusDto> actualDto =
                    objectMapper.readValue(responseJson, new TypeReference<>() {});

            assertThat(actualDto).hasSize(1);
            assertThat(actualDto.get(0)).usingRecursiveComparison().isEqualTo(expectedDto);
            verify(loanStatusService, times(1)).getStatusById(STATUS_ID);
        }

        @ParameterizedTest
        @ValueSource(strings = {"invalid", "+", "%", "_"})
        @DisplayName("400 BadRequest")
        void returnBadRequest_whenInvalidIdFormat(String value) throws Exception {
            mockMvc.perform(get(LOAN_REQUEST_DICTIONARY_STATUSES_URL + "?statusId=" + value))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @Test
        @DisplayName("Если Not Found возвращает пустой массив")
        void returnListEmpty_whenNotFoundByStatusId() throws Exception {
            when(loanStatusService.getStatusById(STATUS_ID)).thenReturn(Optional.empty());

            mockMvc.perform(get(LOAN_REQUEST_DICTIONARY_STATUSES_URL)
                            .param("statusId", String.valueOf(STATUS_ID)))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(0)));

            verify(loanStatusService, times(1)).getStatusById(STATUS_ID);
        }

        @Test
        @DisplayName("Внутренняя ошибка сервера MS LoanRequest Server")
        void returnsInternalServerError_whenServerError() throws Exception {
            when(loanStatusService.getAllStatuses())
                    .thenThrow(new RuntimeException(
                            "Ошибка сервера. Повторите попытку запроса позже."));

            mockMvc.perform(get(LOAN_REQUEST_DICTIONARY_STATUSES_URL))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message")
                            .value("Ошибка сервера. Повторите попытку запроса позже."));

            verify(loanStatusService, times(1)).getAllStatuses();
        }
    }

    @Nested
    @DisplayName("Тест getPurpose")
    class GetPurpose {
        static final String LOAN_REQUEST_DICTIONARY_PURPOSE_URL =
                "/api/v1.0/loanrequest-service/purposes";

        static final Integer PURPOSE_ID = 1;

        @Test
        @DisplayName("Успешное получение справочника целей финансирования")
        void returnListAllPurposeDto_whenRequestOk() throws Exception {
            List<PurposeDto> expectedListDto = List.of(
                    new PurposeDto(1, "working_capital", "Пополнение оборотных средств"),
                    new PurposeDto(2, "equipment", "Покупка оборудования"));

            when(loanPurposeService.getAllPurposes()).thenReturn(expectedListDto);

            String responseJson = mockMvc.perform(get(LOAN_REQUEST_DICTIONARY_PURPOSE_URL))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            List<PurposeDto> actualListDto =
                    objectMapper.readValue(responseJson, new TypeReference<>() {});

            assertThat(actualListDto).hasSize(2).containsAll(expectedListDto);
            verify(loanPurposeService, times(1)).getAllPurposes();
        }

        @Test
        @DisplayName("Внутренняя ошибка сервера")
        void returnsInternalServerError_whenServerError() throws Exception {
            when(loanPurposeService.getAllPurposes())
                    .thenThrow(new RuntimeException(
                            "Ошибка сервера. Повторите попытку запроса позже."));

            mockMvc.perform(get(LOAN_REQUEST_DICTIONARY_PURPOSE_URL))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message")
                            .value("Ошибка сервера. Повторите попытку запроса позже."));

            verify(loanPurposeService, times(1)).getAllPurposes();
        }
    }

    @Nested
    @DisplayName("Тест getPledges")
    class GetPledges {
        static final String LOAN_REQUEST_DICTIONARY_PLEDGES_URL =
                "/api/v1.0/loanrequest-service/dictionary/pledge";

        @Test
        @DisplayName("Успешное получение справочника видов обеспечения обязательств")
        void returnListAllLoanPledgeDto_whenRequestOk() throws Exception {
            List<PledgeDto> expectedListDto = List.of(
                    new PledgeDto(1, "guarantee_of_founders", "Поручительство учредителей"),
                    new PledgeDto(2, "guarantee_of_third_parties", "Поручительство третьих лиц"));

            when(loanPledgeService.getAllPledges()).thenReturn(expectedListDto);

            String responseJson = mockMvc.perform(get(LOAN_REQUEST_DICTIONARY_PLEDGES_URL))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            List<PledgeDto> actualListDto =
                    objectMapper.readValue(responseJson, new TypeReference<>() {});

            assertThat(actualListDto).hasSize(2).containsAll(expectedListDto);
            verify(loanPledgeService, times(1)).getAllPledges();
        }

        @Test
        @DisplayName("Внутренняя ошибка сервера MS LoanRequest Server")
        void returnsInternalServerError_whenServerError() throws Exception {
            when(loanPledgeService.getAllPledges())
                    .thenThrow(new RuntimeException(
                            "Ошибка сервера. Повторите попытку запроса позже."));

            mockMvc.perform(get(LOAN_REQUEST_DICTIONARY_PLEDGES_URL))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message")
                            .value("Ошибка сервера. Повторите попытку запроса позже."));

            verify(loanPledgeService, times(1)).getAllPledges();
        }
    }
}
