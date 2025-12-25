package aston.lab.orchestratorserver.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.ClientIdDto;
import aston.lab.orchestratorserver.integration.client.service.ClientService;
import feign.FeignException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
public class ProcessingClientServiceImplTest {

    @Mock
    private ClientService clientService;

    @InjectMocks
    private ProcessingClientServiceImpl processingClientService;

    @Nested
    @DisplayName("Тесты для метода getNotificationChannels")
    class GetNotificationChannels {

        static final UUID CLIENT_ID = UUID.randomUUID();
        static final UUID X_REQUEST_ID = UUID.randomUUID();
        static final List<ClientIdDto> CLIENT_ID_DTO = List.of(new ClientIdDto(CLIENT_ID));
        static final List<ChannelNotificationDto> CHANNEL_NOTIFICATION_DTO =
                List.of(new ChannelNotificationDto()
                        .clientId(CLIENT_ID)
                        .phoneNumber("+73536402326")
                        .recipient("ivanov22@mail.com"));

        @Test
        @DisplayName("Успешное получение данных")
        void testGetNotificationChannel_Success() {
            when(clientService.getChannelNotification(any(), any()))
                    .thenReturn(ResponseEntity.ok()
                            .header("X-Request-ID", X_REQUEST_ID.toString())
                            .body(CHANNEL_NOTIFICATION_DTO));
            ResponseEntity<List<ChannelNotificationDto>> result =
                    processingClientService.getNotificationChannels(X_REQUEST_ID, CLIENT_ID_DTO);
            assertThat(result.getBody())
                    .hasSize(1)
                    .first()
                    .isEqualTo(CHANNEL_NOTIFICATION_DTO.get(0));
            assertThat(result.getHeaders().get("X-Request-ID"))
                    .first()
                    .isEqualTo(X_REQUEST_ID.toString());
        }

        @Test
        @DisplayName("Клиент не найден (404 NotFound)")
        void testGetNotificationChannel_ClientNotFound() {
            when(clientService.getChannelNotification(any(), any()))
                    .thenThrow(FeignException.NotFound.class);
            assertThrows(
                    FeignException.NotFound.class,
                    () -> processingClientService.getNotificationChannels(
                            X_REQUEST_ID, CLIENT_ID_DTO));
        }

        @Test
        @DisplayName("MS Client не доступен (500 InternalServerError)")
        void testGetNotificationChannel_MsClientServerError() {
            when(clientService.getChannelNotification(any(), any()))
                    .thenThrow(FeignException.InternalServerError.class);
            assertThrows(
                    FeignException.InternalServerError.class,
                    () -> processingClientService.getNotificationChannels(
                            X_REQUEST_ID, CLIENT_ID_DTO));
        }
    }
}
