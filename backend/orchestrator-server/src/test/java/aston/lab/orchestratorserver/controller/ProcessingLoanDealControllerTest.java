package aston.lab.orchestratorserver.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.orchestratorserver.config.constant.ExceptionMessage;
import aston.lab.orchestratorserver.config.constant.HeaderName;
import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.SubRequestIdDto;
import aston.lab.orchestratorserver.exception.DataNotFoundException;
import aston.lab.orchestratorserver.service.ProcessingLoanDealService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProcessingLoanDealController.class)
public class ProcessingLoanDealControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProcessingLoanDealService processingLoanDealService;

    private static final String URL = "/api/v1.0/orchestrator/";
    private static final UUID CLIENT_ID = UUID.randomUUID();
    private static final UUID HEADER_REQUEST_ID = UUID.randomUUID();

    @Nested
    @DisplayName("Тесты метода getNotificationChannelBySubRequestId")
    class GetNotificationChannelBySubRequestId {

        private static final String THIS_URL = URL + "client-contact-details";
        private static final String SUB_REQUEST_ID = "121212-1";
        private static final SubRequestIdDto SUB_REQUEST_ID_DTO =
                SubRequestIdDto.builder().subRequestId(SUB_REQUEST_ID).build();
        private static final ChannelNotificationDto CHANNEL_NOTIFICATION_DTO =
                ChannelNotificationDto.builder()
                        .clientId(CLIENT_ID)
                        .recipient("mail@mail.com")
                        .phoneNumber("+73536402326")
                        .build();

        @Test
        @DisplayName("Успешное получение каналов уведомления - 200 OK")
        public void getNotificationChannelBySubRequestId_200Ok() throws Exception {
            when(processingLoanDealService.getChannelNotification(
                            HEADER_REQUEST_ID, SUB_REQUEST_ID_DTO))
                    .thenReturn(CHANNEL_NOTIFICATION_DTO);
            mockMvc.perform(post(THIS_URL)
                            .header(HeaderName.X_REQUEST_ID, HEADER_REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(SUB_REQUEST_ID_DTO)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.clientId").value(CLIENT_ID.toString()));
        }

        @Test
        @DisplayName("Невалидный subRequestId - 400 BadRequest")
        public void getNotificationChannelBySubRequestId_withInvalidSubRequestId_400BadRequest()
                throws Exception {
            mockMvc.perform(post(THIS_URL)
                            .header(HeaderName.X_REQUEST_ID, HEADER_REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    new SubRequestIdDto("invalid-sub-request-id"))))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(ExceptionMessage.VALIDATION_EXCEPTION));
        }

        @Test
        @DisplayName("Не найдено - 404 NotFound")
        public void getNotificationChannelBySubRequestId_404NotFound() throws Exception {
            when(processingLoanDealService.getChannelNotification(
                            HEADER_REQUEST_ID, SUB_REQUEST_ID_DTO))
                    .thenThrow(new DataNotFoundException("Данные не найдены"));
            mockMvc.perform(post(THIS_URL)
                            .header(HeaderName.X_REQUEST_ID, HEADER_REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(SUB_REQUEST_ID_DTO)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message")
                            .value(ExceptionMessage.CANT_FOUND_DATA_BY_REQUEST));
        }

        @Test
        @DisplayName("Невалидный subRequestId - 500 InternalServerError")
        public void getNotificationChannelBySubRequestId_internalServerError_500()
                throws Exception {
            when(processingLoanDealService.getChannelNotification(
                            HEADER_REQUEST_ID, SUB_REQUEST_ID_DTO))
                    .thenThrow(new InternalError("Ошибка сервера"));
            mockMvc.perform(post(THIS_URL)
                            .header(HeaderName.X_REQUEST_ID, HEADER_REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(SUB_REQUEST_ID_DTO)))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.message").value(ExceptionMessage.SERVER_ERROR));
        }
    }
}
