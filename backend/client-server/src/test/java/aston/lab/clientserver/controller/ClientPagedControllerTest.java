package aston.lab.clientserver.controller;

import aston.lab.clientserver.controller.impl.ClientPagedControllerImpl;
import aston.lab.clientserver.data.model.Meta;
import aston.lab.clientserver.dto.request.ClientPageRequestDto;
import aston.lab.clientserver.dto.response.ClientPageResponseDto;
import aston.lab.clientserver.dto.response.ClientPagedResponseDto;
import aston.lab.clientserver.exception.handler.GlobalExceptionHandler;
import aston.lab.clientserver.service.ClientPagedService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ClientPagedControllerTest {

    @Mock
    private ClientPagedService clientPagedService;

    @InjectMocks
    private ClientPagedControllerImpl clientPagedController;

    private MockMvc mockMvc;

    private static final String BASE_URL = "/api/client/v1.0/clients/list";

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(clientPagedController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // Универсальный метод для выполнения GET запроса с параметрами
    private ResultActions performGetClients(String page, String size,
                                            String order, String isActive) throws Exception {
        return mockMvc.perform(get(BASE_URL)
                .param("page", page)
                .param("size", size)
                .param("sortClientName", order)
                .param("isActive", isActive)
                .header("X-User-Id", "test-user-id")
                .header("X-User-Role", "USER")
                .contentType(MediaType.APPLICATION_JSON));
    }

    // Метод для проверки, что DTO соответствует ожидаемым параметрам
    private boolean isExpectedRequestDto(ClientPageRequestDto dto, String order, int page, int size,
                                         boolean isActive) {
        return dto.getSortClientName().equals(order) &&
                dto.getPage() == page &&
                dto.getSize() == size &&
                Boolean.parseBoolean(dto.getIsActive()) == isActive;
    }

    @Test
    void getClientsData_Success_ReturnsOk() throws Exception {
        ClientPagedResponseDto expectedResponse = createActiveClientsResponse(5, "ASC");

        when(clientPagedService.getClients(any(ClientPageRequestDto.class)))
                .thenReturn(expectedResponse);

        String response = performGetClients("1", "5", "ASC",
                "true")
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        ClientPagedResponseDto actualResponse = new ObjectMapper().readValue(response, ClientPagedResponseDto.class);
        assertThat(actualResponse).usingRecursiveComparison().isEqualTo(expectedResponse);

        verify(clientPagedService).getClients(argThat(dto -> isExpectedRequestDto(dto, "ASC", 1, 5,
                true)));
    }

    @Test
    void getClientsData_InvalidOrder_BadRequest() throws Exception {
        performGetClients("1", "5", "INVALID", "true")
                .andExpect(status().isBadRequest());

        verifyNoInteractions(clientPagedService);
    }

    @Test
    void getClientsData_NegativeLimit_BadRequest() throws Exception {
        performGetClients("1", "-1", "ASC", "true")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verifyNoInteractions(clientPagedService);
    }

    @Test
    void getClientsData_InvalidIsActive_BadRequest() throws Exception {
        performGetClients("1", "5", "ASC", "invalid")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verifyNoInteractions(clientPagedService);
    }

    @Test
    void getClientsData_InvalidPage_BadRequest() throws Exception {
        performGetClients("0", "5", "ASC", "true")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verifyNoInteractions(clientPagedService);
    }

    @Test
    void getClientsData_CustomPageSize_Success() throws Exception {
        ClientPagedResponseDto expectedResponse = createActiveClientsResponse(10, "ASC");

        when(clientPagedService.getClients(argThat(dto -> isExpectedRequestDto(dto, "ASC", 1, 10,
                true))))
                .thenReturn(expectedResponse);

        String response = performGetClients("1", "10", "ASC",
                "true")
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        ClientPagedResponseDto actualResponse = new ObjectMapper().readValue(response, ClientPagedResponseDto.class);
        assertThat(actualResponse).usingRecursiveComparison().isEqualTo(expectedResponse);

        verify(clientPagedService).getClients(any());
    }

    @Test
    void getClientsData_ActiveClientOnly_Success() throws Exception {
        ClientPagedResponseDto expectedResponse = createActiveClientOnlyResponse(5, "ASC");

        when(clientPagedService.getClients(argThat(dto -> isExpectedRequestDto(dto, "ASC", 1, 5,
                true))))
                .thenReturn(expectedResponse);

        String response = performGetClients("1", "5", "ASC",
                "true")
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        ClientPagedResponseDto actualResponse = new ObjectMapper().readValue(response, ClientPagedResponseDto.class);
        assertThat(actualResponse).usingRecursiveComparison().isEqualTo(expectedResponse);

        verify(clientPagedService, times(1)).getClients(any());
    }

    @Test
    void getClientsData_InactiveClients_Success() throws Exception {
        ClientPagedResponseDto expectedResponse = createInactiveClientsResponse();

        when(clientPagedService.getClients(argThat(dto -> isExpectedRequestDto(dto, "ASC", 1, 5,
                false))))
                .thenReturn(expectedResponse);

        String response = performGetClients("1", "5", "ASC",
                "false")
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        ClientPagedResponseDto actualResponse = new ObjectMapper().readValue(response, ClientPagedResponseDto.class);
        assertThat(actualResponse).usingRecursiveComparison().isEqualTo(expectedResponse);

        verify(clientPagedService, times(1)).getClients(any());
    }

    // Вспомогательные методы создания DTO
    private ClientPagedResponseDto createActiveClientsResponse(int totalPages, String order) {
        ClientPageResponseDto clientDto = ClientPageResponseDto.builder()
                .inn("6321323773")
                .ogrn("1136320021200")
                .nameClient("ООО ИТекстиль")
                .isActive(true)
                .build();

        return ClientPagedResponseDto.builder()
                .totalItems(List.of(clientDto))
                .meta(Meta.builder()
                        .page(1)
                        .totalPages(totalPages)
                        .sortClientName(order)
                        .build())
                .build();
    }

    private ClientPagedResponseDto createActiveClientOnlyResponse(int totalPages, String order) {
        return createActiveClientsResponse(totalPages, order);
    }

    private ClientPagedResponseDto createInactiveClientsResponse() {
        ClientPageResponseDto clientDto = ClientPageResponseDto.builder()
                .inn("1234567890")
                .ogrn("1234567890123")
                .nameClient("ООО Тестовое")
                .isActive(false)
                .build();

        return ClientPagedResponseDto.builder()
                .totalItems(List.of(clientDto))
                .meta(Meta.builder()
                        .page(1)
                        .totalPages(1)
                        .sortClientName("ASC")
                        .build())
                .build();
    }

}
