package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.controller.impl.EmployeeDeleteControllerImpl;
import aston.lab.employeeserver.exception.handler.GlobalExceptionHandler;
import aston.lab.employeeserver.service.EmployeeDeleteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Disabled
@ExtendWith(MockitoExtension.class)
public class EmployeeDeleteControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    {
        objectMapper.registerModule(new JavaTimeModule());
    }

    private MockMvc mockMvc;

    @Mock
    private EmployeeDeleteService employeeService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new EmployeeDeleteControllerImpl(employeeService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        EmployeeDeleteControllerImpl controller = new EmployeeDeleteControllerImpl(employeeService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("Успешное логическое удаление сотрудника")
    void updateEmployeeDeletionStatus_Returns200() throws Exception {
        UUID employeeId = UUID.randomUUID();

        String json = """
                    {
                        "is_deleted": true,
                        "end_date": "2025-12-31"
                    }
                """;

        doNothing().when(employeeService).deleteEmployee(eq(employeeId), any());

        mockMvc.perform(patch("/api/v1.0/employees/" + employeeId + "/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        verify(employeeService, times(1)).deleteEmployee(eq(employeeId), any());
    }

    @Test
    @DisplayName("Ошибка при некорректном JSON при удалении сотрудника")
    void updateEmployeeDeletionStatus_Returns400WhenInvalidJson() throws Exception {
        UUID employeeId = UUID.randomUUID();

        String invalidJson = "INVALID JSON";

        mockMvc.perform(patch("/api/v1.0/employees/" + employeeId + "/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(employeeService, never()).deleteEmployee(any(), any());
    }

}
