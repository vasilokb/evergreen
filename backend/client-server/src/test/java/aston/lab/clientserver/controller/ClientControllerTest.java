package aston.lab.clientserver.controller;

import aston.lab.clientserver.controller.impl.ClientControllerImpl;
import aston.lab.clientserver.dto.response.ClientFindByIdDto;
import aston.lab.clientserver.exception.ResourceNotFoundException;
import aston.lab.clientserver.exception.handler.GlobalExceptionHandler;
import aston.lab.clientserver.service.ClientRepresentativeService;
import aston.lab.clientserver.service.ClientService;
import aston.lab.clientserver.utility.TestUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.UUID;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@Import({ClientControllerTest.MockConfig.class, GlobalExceptionHandler.class})
class ClientControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ClientService clientService;

    @Mock
    private ClientRepresentativeService clientRepresentativeService;

    private ClientFindByIdDto clientFindByIdDto;

    @TestConfiguration
    static class MockConfig {
        @Bean
        public ClientService clientService() {
            return Mockito.mock(ClientService.class);
        }

        @Bean
        public ClientRepresentativeService clientRepresentativeService() {
            return Mockito.mock(ClientRepresentativeService.class);
        }
    }

    @BeforeAll
    static void initTestUtils() {
        TestUtils.setUp();
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ClientControllerImpl(clientService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        clientFindByIdDto = ClientFindByIdDto.builder()
                .inn("6321323773")
                .ogrn("1136320021200")
                .nameClient("ООО ИТекстиль")
                .fullNameClient("ИнструментТекстиль")
                .isActive(true)
                .build();
    }

    @Test
    @DisplayName("Тест на успешный поиск по id")
    void testFindClientByIdSuccess() throws Exception {
        UUID id = UUID.randomUUID();

        when(clientService.findClientById(id.toString())).thenReturn(clientFindByIdDto);

        mockMvc.perform(get("/api/client/v1.0/clients/{id}", id.toString())
                        .header("Authorization", "Bearer dummy-token")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(clientService, times(1)).findClientById(id.toString());
    }

    @Test
    @DisplayName("Тест на поиск по id: Клиент не найден")
    void testNotFoundClientByIdFailure() throws Exception {
        String wrongId = "f40b55ab-f9ce-488b-8d36-3615b2599487";

        doThrow(new ResourceNotFoundException("Клиент не найден"))
                .when(clientService).findClientById(wrongId);

        mockMvc.perform(get("/api/client/v1.0/clients/{id}", wrongId)
                        .header("Authorization", "Bearer dummy-token")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Клиент не найден"))
                .andExpect(jsonPath("$.status").value("404 NOT_FOUND"));

        verify(clientService, times(1)).findClientById(wrongId);
    }

}
