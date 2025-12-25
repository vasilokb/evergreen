package aston.lab.limitserver.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.limitserver.data.constant.DecisionStatus;
import aston.lab.limitserver.dto.LimitResponseDto;
import aston.lab.limitserver.exception.LimitNotFoundException;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

public class LimitAdminServerControllerTest extends AbstractMvcTest {

    private static final String LIMIT_SERVER_URL = "/api/v1.0/limit-service";
    private static final UUID LIMIT_ID = UUID.randomUUID();
    private static final UUID LOAN_REQUEST_ID = UUID.randomUUID();
    private static final UUID MANAGER_ID = UUID.randomUUID();

    private static final LimitResponseDto LIMIT_RESPONSE_DTO = LimitResponseDto.builder()
            .limitId(LIMIT_ID)
            .loanRequestId(LOAN_REQUEST_ID)
            .approvedAmount(BigDecimal.valueOf(50000000).toPlainString())
            .approvedTermMonths(36)
            .approvedRate(13)
            .remainingAmount(BigDecimal.valueOf(30000000).toPlainString())
            .decisionValidUntil(OffsetDateTime.parse("2035-01-01T12:00:00+00:00"))
            .managerId(MANAGER_ID)
            .decisionDate(OffsetDateTime.parse("2025-01-01T12:00:00+00:00"))
            .decisionStatus(DecisionStatus.APPROVED.toString())
            .build();

    @Nested
    @DisplayName("Получить информацию о лимите по UUID заявки на кредит")
    class GetLimitInfoById {

        @Test
        @DisplayName("Успешный поиск лимита по UUID заявки")
        void returnsLimitResponseDto_whenLimitIsFound() throws Exception {
            when(limitServerAdminService.getLimitInfoById(LOAN_REQUEST_ID))
                    .thenReturn(LIMIT_RESPONSE_DTO);
            String responseJson = mockMvc.perform(
                            get(LIMIT_SERVER_URL + "/limit/" + LOAN_REQUEST_ID))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            LimitResponseDto response =
                    objectMapper.readValue(responseJson, LimitResponseDto.class);
            assertEquals(LIMIT_RESPONSE_DTO, response);
        }

        @Test
        @DisplayName("Запрос c некорректным параметром UUID")
        public void returnsBadRequest_whenLimitUUIDIncorrect() throws Exception {
            mockMvc.perform(get(LIMIT_SERVER_URL + "/limit/incorrectUUID"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @Test
        @DisplayName("Лимит не найден")
        public void returnsNotFound_whenLimitIsNotFound() throws Exception {
            when(limitServerAdminService.getLimitInfoById(Mockito.any()))
                    .thenThrow(new LimitNotFoundException("Данные не найдены."));
            String testUUID = UUID.randomUUID().toString();
            mockMvc.perform(get(LIMIT_SERVER_URL + "/limit/" + testUUID))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Данные не найдены."));
            verify(limitServerAdminService).getLimitInfoById(UUID.fromString(testUUID));
        }
    }

    @Nested
    @DisplayName("Удалить информацию о лимите по UUID заявки на кредит")
    class DeleteLimitInfoById {

        @Test
        @DisplayName("Успешное удаление лимита по UUID заявки")
        void returnsLimitResponseDto_whenLimitIsFound() throws Exception {
            when(limitServerAdminService.deleteLimitInfoById(LOAN_REQUEST_ID))
                    .thenReturn(LIMIT_RESPONSE_DTO);
            String responseJson = mockMvc.perform(
                            delete(LIMIT_SERVER_URL + "/limit/" + LOAN_REQUEST_ID))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            LimitResponseDto response =
                    objectMapper.readValue(responseJson, LimitResponseDto.class);
            assertEquals(LIMIT_RESPONSE_DTO, response);
        }

        @Test
        @DisplayName("Запрос c некорректным параметром UUID")
        public void returnsBadRequest_whenLimitUUIDIncorrect() throws Exception {
            mockMvc.perform(get(LIMIT_SERVER_URL + "/limit/incorrectUUID"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @Test
        @DisplayName("Лимит не найден")
        public void returnsNotFound_whenLimitIsNotFound() throws Exception {
            when(limitServerAdminService.getLimitInfoById(Mockito.any()))
                    .thenThrow(new LimitNotFoundException("Лимит не найден."));
            String testUUID = UUID.randomUUID().toString();
            mockMvc.perform(get(LIMIT_SERVER_URL + "/limit/" + testUUID))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Лимит не найден."));
            verify(limitServerAdminService).getLimitInfoById(UUID.fromString(testUUID));
        }
    }

    @Nested
    @DisplayName("Получить информацию о всех лимитах")
    class GetAllLimitInfo {

        @Test
        @DisplayName("Успешное получение информации о всех лимитах")
        void returnsLimitResponseDto_whenRequestOk() throws Exception {
            List<LimitResponseDto> list = List.of(LIMIT_RESPONSE_DTO);
            when(limitServerAdminService.getAllLimitInfo()).thenReturn(list);
            String responseJson = mockMvc.perform(get(LIMIT_SERVER_URL + "/limit"))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            List<LimitResponseDto> response =
                    Arrays.asList(objectMapper.readValue(responseJson, LimitResponseDto[].class));
            assertEquals(list, response);
        }
    }
}
