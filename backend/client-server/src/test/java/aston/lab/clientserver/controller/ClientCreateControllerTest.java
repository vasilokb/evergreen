package aston.lab.clientserver.controller;

import aston.lab.clientserver.controller.impl.ClientCreateControllerImpl;
import aston.lab.clientserver.dto.request.ClientRequestDto;
import aston.lab.clientserver.dto.response.ClientResponseDto;
import aston.lab.clientserver.exception.handler.GlobalExceptionHandler;
import aston.lab.clientserver.service.ClientCreateService;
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
import org.testcontainers.shaded.com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@Import({ClientControllerTest.MockConfig.class, GlobalExceptionHandler.class})
public class ClientCreateControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ClientCreateService clientCreateService;

    private ClientRequestDto clientRequestDto;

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
                .standaloneSetup(new ClientCreateControllerImpl(clientCreateService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        var someId = UUID.randomUUID().toString();

        clientRequestDto = ClientRequestDto.builder()
                .okvedId(someId)
                .businessVolId(someId)
                .clientRepresentativeId(someId)
                .curAccId("12345678901234567890")
                .formOwnershipId(someId)
                .nameClient("ООО ИТекстиль")
                .fullNameClient("ООО ИТекстиль")
                .addressLegal("Самарская область, г. Тольятти")
                .managerId(someId)
                .revenue(BigDecimal.ONE)
                .telNumber(List.of("+73536402326"))
                .inn("6321323773")
                .ogrn("1136320021512")
                .categoryId(someId)
                .build();

    }

    @Test
    @DisplayName("Успешное создание клиента при корректном заполнении полей")
    void whenCreateClientCorrect_thenCreated() throws Exception {
        when(clientCreateService.saveClient(any(ClientRequestDto.class), anyString()))
                .thenReturn(new ClientResponseDto());

        String requestEmployeeId = UUID.randomUUID().toString();
        mockMvc.perform(
                post("/api/client/v1.0/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(clientRequestDto))
                        .header("X-User-Id", requestEmployeeId)
        ).andExpect(status().isCreated());

        verify(clientCreateService, times(1)).saveClient(eq(clientRequestDto), eq(requestEmployeeId));
    }

    @Test
    @DisplayName("'400 bad request' при некорректном заполнении полей")
    void whenCreateClientIncorrect_thenBadRequest() throws Exception {
        clientRequestDto.setTelNumber(List.of("8734569273"));
        clientRequestDto.setCategoryId(String.valueOf(UUID.fromString("00000000-0000-0000-0000-000000000000")));

        mockMvc.perform(
                post("/api/client/v1.0/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(clientRequestDto))
                        .header("X-User-Id", UUID.randomUUID().toString())
        ).andExpect(status().isBadRequest());
    }

}
