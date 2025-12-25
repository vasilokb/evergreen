package aston.lab.currentaccount.service.impl;

import aston.lab.currentaccount.integration.client.dto.ClientInfoDto;
import aston.lab.currentaccount.integration.client.feign.ClientServiceClient;
import aston.lab.currentaccount.integration.client.service.ClientService;
import aston.lab.currentaccount.integration.client.service.impl.ClientServiceImpl;
import aston.lab.currentaccount.service.validator.ValidationService;
import aston.lab.currentaccount.util.MessageUtils;
import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unit-тесты для ClientServiceClient")
class ClientServiceImplTest {

    private ClientServiceClient clientServiceClient;
    private ValidationService validator;
    private ClientService clientService;
    private MessageUtils messageUtils;


    @BeforeEach
    void setUp() {
        clientServiceClient = mock(ClientServiceClient.class);
        validator = mock(ValidationService.class);
        messageUtils = mock(MessageUtils.class);
        clientService = new ClientServiceImpl(clientServiceClient, validator, messageUtils);
    }

    @Test
    @DisplayName("Обращение к Client server, с успехом ")
    void getClientInfo_success() {
        UUID clientId = UUID.fromString("123e4567-e89b-12d3-a456-426655440002");
        ClientInfoDto dto = ClientInfoDto.builder()
                .nameClient("Test")
                .innClient("1234567890")
                .ogrnClient("1234567890123")
                .build();

        when(clientServiceClient.getClientById(clientId)).thenReturn(dto);
        when(messageUtils.getMessage("error.bad.request", clientId))
                .thenReturn("clientId cannot be null");

        ClientInfoDto result = clientService.getClientInfo(clientId);

        assertEquals("Test", result.getNameClient());
        verify(validator).requireNotNullIllegalArgument(clientId, "clientId cannot be null");
    }

    @Test
    @DisplayName("Обращение к Client server, не найден клиент")
    void getClientInfo_notFound() {
        UUID clientId = UUID.randomUUID();

        when(clientServiceClient.getClientById(clientId))
                .thenThrow(FeignException.NotFound.class);

        assertThrows(FeignException.NotFound.class, () -> clientService.getClientInfo(clientId));
    }

    @Test
    @DisplayName("Обращение к Client server, нет доступа к серверу")
    void getClientInfo_externalError() {
        UUID clientId = UUID.randomUUID();

        when(clientServiceClient.getClientById(clientId))
                .thenThrow(FeignException.FeignClientException.class);

        assertThrows(FeignException.FeignClientException.class, () -> clientService.getClientInfo(clientId));
    }
}