package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.controller.impl.PositionControllerImpl;
import aston.lab.employeeserver.dto.response.PositionsResponseDto;
import aston.lab.employeeserver.exception.handler.GlobalExceptionHandler;
import aston.lab.employeeserver.service.PositionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.Collections;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class PositionControllerImplTest {

    private MockMvc mockMvc;

    @Mock
    private PositionService positionService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new PositionControllerImpl(positionService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("Успешное получение списка позиций — пустой список")
    void getAllPositionsTest() throws Exception {
        var responseBody = new PositionsResponseDto(Collections.emptyList());
        String expectedJson = """
                {
                    "positions": []
                }
                """;

        when(positionService.getAllPositions()).thenReturn(responseBody);

        mockMvc.perform(get("/api/v1.0/employees/positions"))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedJson))
                .andDo(print());
    }

    @Test
    @DisplayName("Ошибка при получении списка позиций")
    void testGetAllPositionsThrowsException() throws Exception {
        when(positionService.getAllPositions())
                .thenThrow(new RuntimeException("Ошибка получения позиций"));

        mockMvc.perform(get("/api/v1.0/employees/positions"))
                .andExpect(status().is5xxServerError())
                .andDo(print());
    }

}
