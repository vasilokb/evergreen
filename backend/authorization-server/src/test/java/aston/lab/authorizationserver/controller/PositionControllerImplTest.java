package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.controller.impl.PositionControllerImpl;
import aston.lab.authorizationserver.dto.response.PositionsResponseDto;
import aston.lab.authorizationserver.service.PositionService;
import org.junit.jupiter.api.BeforeEach;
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
                .build();
    }

    @Test
    void getAllPositionsTest() throws Exception {
        var responseBody = new PositionsResponseDto(Collections.emptyList());
        String expectedJson = """
                {
                    "positions": []
                }
                """;

        when(positionService.getAllPositions()).thenReturn(responseBody);

        mockMvc.perform(get("/v1.0/employees/position"))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedJson))
                .andDo(print());
    }

}
