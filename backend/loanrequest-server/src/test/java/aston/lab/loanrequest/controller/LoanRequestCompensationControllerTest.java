package aston.lab.loanrequest.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.loanrequest.dto.MessageResponseDto;
import aston.lab.loanrequest.exception.InternalServerErrorException;
import aston.lab.loanrequest.service.LoanRequestCompensationService;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = LoanRequestCompensationController.class)
public class LoanRequestCompensationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoanRequestCompensationService loanRequestCompensationService;

    private static final UUID LOAN_REQUEST_ID = UUID.randomUUID();
    private static final String URL = "/api/v1.0/loanrequest-service/";

    @Nested
    @DisplayName("тесты для метода cancelStatusChangeByOrchestrator")
    class CancelStatusChangeByOrchestrator {

        private static final String STATUS_URL = URL + "/status";

        private static final String SUBREQUEST_URL = URL + "/subrequest/{subRequestId}";

        @ParameterizedTest
        @ValueSource(
                strings = {
                    "APPROVED",
                    "CLOSED",
                    "DRAFT",
                    "PRELIMINARY_APPROVED",
                    "REJECTED_DUE_TO_EXPIRY",
                    "UNDER_REVIEW",
                    "UNDER_APPROVAL",
                    "REJECTED_BY_BANK_INITIATIVE",
                    "REJECTED_BY_CLIENT_INITIATIVE"
                })
        @DisplayName("Успешная отмена статуса (200 ОК)")
        void cancelStatusChangeByOrchestrator_200Ok(String oldStatus) throws Exception {
            when(loanRequestCompensationService.cancelStatusByOrchestrator(
                            LOAN_REQUEST_ID, oldStatus))
                    .thenReturn(MessageResponseDto.builder()
                            .message("Статус заявки успешно изменен")
                            .build());
            mockMvc.perform(delete(STATUS_URL)
                            .param("loanRequestId", LOAN_REQUEST_ID.toString())
                            .param("status", oldStatus))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("Статус заявки успешно изменен"));
        }

        @ParameterizedTest
        @CsvSource({"2f375124-36ee-445c-af4f-e795b41abd6c, ", " , APPROVED", "Invalid, APPROVED"})
        @DisplayName("Невалидные параметры в query (400 BadRequest")
        void cancelStatusChangeByOrchestrator_invalidQuery(String loanRequestId, String status)
                throws Exception {
            mockMvc.perform(delete(STATUS_URL)
                            .param("loanRequestId", loanRequestId)
                            .param("status", status))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @Test
        @DisplayName("Невалидный статус (400 BadRequest)")
        void cancelStatusChangeByOrchestrator_invalidStatus() throws Exception {
            String status = "Invalid";
            when(loanRequestCompensationService.cancelStatusByOrchestrator(LOAN_REQUEST_ID, status))
                    .thenThrow(IllegalArgumentException.class);
            mockMvc.perform(delete(STATUS_URL)
                            .param("loanRequestId", LOAN_REQUEST_ID.toString())
                            .param("status", status))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @Test
        @DisplayName("Заявка не найдена (404 NotFound)")
        void cancelStatusChangeByOrchestrator_NotFound() throws Exception {
            String status = "APPROVED";
            when(loanRequestCompensationService.cancelStatusByOrchestrator(LOAN_REQUEST_ID, status))
                    .thenThrow(NoSuchElementException.class);
            mockMvc.perform(delete(STATUS_URL)
                            .param("loanRequestId", LOAN_REQUEST_ID.toString())
                            .param("status", status))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message")
                            .value("Сервер не может найти данные согласно запросу."));
        }

        @Test
        @DisplayName("Ошибка сервера (500 ServerError)")
        void cancelStatusChangeByOrchestrator_InternalServerError() throws Exception {
            String status = "APPROVED";
            when(loanRequestCompensationService.cancelStatusByOrchestrator(LOAN_REQUEST_ID, status))
                    .thenThrow(new InternalServerErrorException(
                            "Ошибка сервера. Повторите попытку позже"));
            mockMvc.perform(delete(STATUS_URL)
                            .param("loanRequestId", LOAN_REQUEST_ID.toString())
                            .param("status", status))
                    .andExpect(status().isInternalServerError())
                    .andExpect(
                            jsonPath("$.message").value("Ошибка сервера. Повторите попытку позже"));
        }

        @Nested
        @DisplayName("Тесты для метода cancelSubRequestCreateByOrchestrator")
        class CancelSubRequestCreationByOrchestrator {
            @ParameterizedTest
            @ValueSource(
                    strings = {
                        "1aeb6681-2bd1-1969-85ce-6960e7a52655",
                        "00000000-0000-4000-8000-000000000000",
                        "ffffffff-ffff-5fff-afff-ffffffffffff"
                    })
            @DisplayName("Успешная отмена дочерней заявки (200 ОК)")
            void cancelSubRequestCreateByOrchestrator_200Ok(String subRequestId) throws Exception {
                when(loanRequestCompensationService.cancelSubRequestByOrchestrator(
                                UUID.fromString(subRequestId)))
                        .thenReturn(MessageResponseDto.builder()
                                .message("Дочерняя заявка успешно отменена.")
                                .build());
                mockMvc.perform(delete(SUBREQUEST_URL, subRequestId))
                        .andExpect(status().isOk())
                        .andExpect(
                                jsonPath("$.message").value("Дочерняя заявка успешно отменена."));
            }

            @ParameterizedTest
            @ValueSource(
                    strings = {
                        "1aeb6681-2bd1-4969-95ce-6960e7a5265",
                        "1aeb6681-2bd1-4969-95ce-6960e7a52655A",
                        "1aeb6681-2bd1-4969-95ce-6960e7a5265z",
                        "1aeb6681-2bd1-4969-95ce-6960e7a5265G",
                        "1aeb6681-2bd1-0969-95ce-6960e7a52655",
                        "1aeb6681-2bd1-6969-95ce-6960e7a52655",
                        "1aeb6681-2bd1-1969-05ce-6960e7a52655",
                        "1aeb6681-2bd1-1969-c5ce-6960e7a52655"
                    })
            @DisplayName("Невалидные параметры subRequestId (400 BadRequest)")
            void cancelSubRequestCreateByOrchestrator_invalidSubRequestId(String subRequestId)
                    throws Exception {
                mockMvc.perform(delete(SUBREQUEST_URL, subRequestId))
                        .andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.message")
                                .value("Некорректный запрос. Проверьте параметры."));
            }

            @Test
            @DisplayName("Ошибка сервера (500 ServerError)")
            void cancelSubRequestCreateByOrchestrator_InternalServerError() throws Exception {
                when(loanRequestCompensationService.cancelSubRequestByOrchestrator(LOAN_REQUEST_ID))
                        .thenThrow(new InternalServerErrorException(
                                "Ошибка сервера. Повторите попытку позже"));
                mockMvc.perform(delete(SUBREQUEST_URL, LOAN_REQUEST_ID.toString()))
                        .andExpect(status().isInternalServerError())
                        .andExpect(jsonPath("$.message")
                                .value("Ошибка сервера. Повторите попытку позже"));
            }
        }
    }
}
