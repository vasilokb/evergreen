package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.controller.impl.EmployeeQueryControllerImpl;
import aston.lab.employeeserver.exception.handler.GlobalExceptionHandler;
import aston.lab.employeeserver.service.EmployeeSearchService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class EmployeeQueryControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    {
        objectMapper.registerModule(new JavaTimeModule());
    }

    private MockMvc mockMvc;

    @Mock
    private EmployeeSearchService employeeService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new EmployeeQueryControllerImpl(employeeService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        EmployeeQueryControllerImpl controller = new EmployeeQueryControllerImpl(employeeService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("Успешное получение сотрудников по пагинации")
    void getEmployeePageResponseDto_Returns200() throws Exception {
        String query = "?sort=-phoneNumber&lastName=Иванов&page=3&size=20&role=ADMIN&status=active";

        mockMvc.perform(get("/api/v1.0/employees".concat(query)))
                .andDo(print())
                .andExpect(status().isOk());

        verify(employeeService, times(1)).searchEmployees(any(), any(),
                any(), any(), any(), any());
    }

    @Test
    @DisplayName("Ошибка валидации параметров")
    void getEmployeePageResponseDto_Returns400() throws Exception {
        String query = "?sort=-phone1Number&lastName=Иванов&page=3&size=10&role=ADMIN&status=active";

        mockMvc.perform(get("/api/v1.0/employees".concat(query)))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(employeeService, times(0)).searchEmployees(any(), any(),
                any(), any(), any(), any());
    }

}
