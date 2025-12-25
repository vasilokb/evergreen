package aston.lab.clientserver.controller;

import aston.lab.clientserver.controller.impl.ClientSearchControllerImpl;
import aston.lab.clientserver.dto.response.ClientItem;
import aston.lab.clientserver.dto.response.ClientSearchResponseDto;
import aston.lab.clientserver.exception.CheckValidationException;
import aston.lab.clientserver.exception.ResourceNotFoundException;
import aston.lab.clientserver.exception.handler.GlobalExceptionHandler;
import aston.lab.clientserver.service.ClientSearchService;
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
import java.util.List;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@Import({ClientControllerTest.MockConfig.class, GlobalExceptionHandler.class})
public class ClientSearchControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ClientSearchService clientSearchService;

    @TestConfiguration
    static class MockConfig {
        @Bean
        public ClientSearchService clientSearchService() {
            return Mockito.mock(ClientSearchService.class);
        }
    }

    @BeforeAll
    static void initTestUtils() {
        TestUtils.setUp();
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ClientSearchControllerImpl(clientSearchService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("Успешный поиск клиентов")
    void searchClients_Success() throws Exception {
        ClientItem clientItem = ClientItem.builder()
                .clientName("ООО 'ИТекстиль'")
                .inn("6321322525")
                .ogrn("1136320021512")
                .isActive(true)
                .build();

        ClientSearchResponseDto responseDto = ClientSearchResponseDto.builder()
                .clients(List.of(clientItem))
                .build();

        when(clientSearchService.searchClients("текстиль", "6321322525", "1136320021512"))
                .thenReturn(responseDto);

        mockMvc.perform(get("/api/client/v1.0/clients/search")
                        .param("name", "текстиль")
                        .param("inn", "6321322525")
                        .param("ogrn", "1136320021512")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clients[0].clientName").value("ООО 'ИТекстиль'"))
                .andExpect(jsonPath("$.clients[0].inn").value("6321322525"))
                .andExpect(jsonPath("$.clients[0].ogrn").value("1136320021512"))
                .andExpect(jsonPath("$.clients[0].isActive").value(true));

        verify(clientSearchService, times(1)).searchClients("текстиль", "6321322525",
                "1136320021512");
        verifyNoMoreInteractions(clientSearchService);
    }

    @Test
    @DisplayName("Поиск клиента - Клиенты не найдены (валидные параметры)")
    void searchClients_NotFound() throws Exception {
        String name = "Abibas";
        String inn = "6321322526";
        String ogrn = "1136320021512";

        doThrow(new ResourceNotFoundException("Клиенты не найдены"))
                .when(clientSearchService).searchClients(name, inn, ogrn);

        mockMvc.perform(get("/api/client/v1.0/clients/search")
                        .param("name", name)
                        .param("inn", inn)
                        .param("ogrn", ogrn)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Клиенты не найдены"))
                .andExpect(jsonPath("$.status").value("404 NOT_FOUND"));

        verify(clientSearchService, times(1)).searchClients(name, inn, ogrn);
        verifyNoMoreInteractions(clientSearchService);
    }

    @Test
    @DisplayName("Ошибка валидации: ИНН некорректен")
    void searchClients_InvalidInn() throws Exception {
        String name = "Abibas";
        String inn = "63213258";
        String ogrn = "1136320021512";

        when(clientSearchService.searchClients(name, inn, ogrn))
                .thenThrow(new CheckValidationException("ИНН должен содержать 10 или 12 цифр."));

        mockMvc.perform(get("/api/client/v1.0/clients/search")
                        .param("name", name)
                        .param("inn", inn)
                        .param("ogrn", ogrn)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("400 BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("ИНН должен содержать 10 или 12 цифр."));

        verify(clientSearchService, times(1)).searchClients(name, inn, ogrn);
    }

    @Test
    @DisplayName("Ошибка валидации: ОГРН некорректен")
    void searchClients_InvalidOgrn() throws Exception {
        String name = "Abibas";
        String inn = "6321322526";
        String ogrn = "11363";

        when(clientSearchService.searchClients(name, inn, ogrn))
                .thenThrow(new CheckValidationException("ОГРН должен содержать 13 или 15 цифр."));

        mockMvc.perform(get("/api/client/v1.0/clients/search")
                        .param("name", name)
                        .param("inn", inn)
                        .param("ogrn", ogrn)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("400 BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("ОГРН должен содержать 13 или 15 цифр."));

        verify(clientSearchService, times(1)).searchClients(name, inn, ogrn);
    }

    @Test
    @DisplayName("Ошибка валидации: отсутствуют параметры поиска")
    void searchClients_MissingParameters() throws Exception {
        when(clientSearchService.searchClients(null, null, null))
                .thenThrow(new CheckValidationException("Необходимо указать хотя бы один параметр поиска: название, " +
                        "ИНН или ОГРН."));

        mockMvc.perform(get("/api/client/v1.0/clients/search")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("400 BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Необходимо указать хотя бы один " +
                        "параметр поиска: название, ИНН или ОГРН."));

        verify(clientSearchService, times(1)).searchClients(null, null, null);
    }

}
