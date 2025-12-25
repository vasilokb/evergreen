package aston.lab.orchestratorserver.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.ClientIdDto;
import aston.lab.orchestratorserver.service.ProcessingClientService;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProcessingClientController.class)
public class ProcessingClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProcessingClientService clientService;

    static final String URL = "/api/v1.0/orchestrator/";

    @Nested
    @DisplayName("Получение каналов для уведомления")
    class GetNotificationChannel {

        static final String URL_NOTIFICATION = URL + "channel_notification";
        static final UUID CLIENT_ID = UUID.randomUUID();
        static final UUID X_REQUEST_ID = UUID.randomUUID();
        static final List<ClientIdDto> CLIENT_ID_DTO = List.of(new ClientIdDto(CLIENT_ID));
        static final List<ChannelNotificationDto> CHANNEL_NOTIFICATION_DTO =
                List.of(new ChannelNotificationDto()
                        .phoneNumber("+73536402326")
                        .recipient("ivanov22@mail.com")
                        .clientId(CLIENT_ID));

        @Test
        @DisplayName("Успешное получение данных")
        void testGetNotificationChannel_Success() throws Exception {
            when(clientService.getNotificationChannels(X_REQUEST_ID, CLIENT_ID_DTO))
                    .thenReturn(ResponseEntity.ok()
                            .header("X-Request-ID", X_REQUEST_ID.toString())
                            .body(CHANNEL_NOTIFICATION_DTO));
            mockMvc.perform(post(URL_NOTIFICATION)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("X-Request-ID", X_REQUEST_ID.toString())
                            .content(objectMapper.writeValueAsString(CLIENT_ID_DTO)))
                    .andExpect(status().isOk())
                    .andExpect(header().exists("X-Request-ID"))
                    .andExpect(header().string("X-Request-ID", X_REQUEST_ID.toString()));
        }

        @Test
        @DisplayName("Клиент не найден (404 NotFound)")
        void testGetNotificationChannel_ClientNotFound() throws Exception {
            when(clientService.getNotificationChannels(X_REQUEST_ID, CLIENT_ID_DTO))
                    .thenThrow(FeignException.NotFound.class);
            mockMvc.perform(post(URL_NOTIFICATION)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("X-Request-ID", X_REQUEST_ID.toString())
                            .content(objectMapper.writeValueAsString(CLIENT_ID_DTO)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("MS Client не доступен (500 InternalServerError)")
        void testGetNotificationChannel_MsClientServerError() throws Exception {
            when(clientService.getNotificationChannels(X_REQUEST_ID, CLIENT_ID_DTO))
                    .thenThrow(FeignException.InternalServerError.class);
            mockMvc.perform(post(URL_NOTIFICATION)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("X-Request-ID", X_REQUEST_ID.toString())
                            .content(objectMapper.writeValueAsString(CLIENT_ID_DTO)))
                    .andExpect(status().isInternalServerError());
        }
    }
}
