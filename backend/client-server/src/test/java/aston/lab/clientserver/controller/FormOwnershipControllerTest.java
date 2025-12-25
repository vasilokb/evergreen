package aston.lab.clientserver.controller;

import aston.lab.clientserver.controller.impl.FormOwnershipControllerImpl;
import aston.lab.clientserver.exception.ResourceNotFoundException;
import aston.lab.clientserver.exception.handler.GlobalExceptionHandler;
import aston.lab.clientserver.service.FormOwnershipService;
import aston.lab.clientserver.utility.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class FormOwnershipControllerTest {

    MockMvc mockMvc;

    @Mock
    FormOwnershipService formOwnershipService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new FormOwnershipControllerImpl(formOwnershipService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("Тест на успешное получение всех записей")
    void testFindAllFormOwnerships() throws Exception {

        Mockito.when(formOwnershipService.findAllFormOwnerships()).thenReturn(TestUtils.formOwnershipDtoList);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/client/v1.0/clients/formownerships")
                        .header("X-User-Id", "userId")
                        .header("X-User-Role", "role")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(print());

        Mockito.verify(formOwnershipService, Mockito.times(1)).findAllFormOwnerships();
    }

    @Test
    @DisplayName("Тест на пустой список")
    void testNotFoundAllFormOwnerships() throws Exception {

        Mockito.when(formOwnershipService.findAllFormOwnerships()).thenThrow(new ResourceNotFoundException("Информация не найдена"));


        mockMvc.perform(MockMvcRequestBuilders.get("/api/client/v1.0/clients/formownerships")
                        .header("X-User-Id", "userId")
                        .header("X-User-Role", "role")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andDo(print());

        Mockito.verify(formOwnershipService, Mockito.times(1)).findAllFormOwnerships();
    }

}
