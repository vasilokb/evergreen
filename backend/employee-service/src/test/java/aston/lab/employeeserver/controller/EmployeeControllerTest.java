package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.controller.impl.EmployeeControllerImpl;
import aston.lab.employeeserver.exception.handler.GlobalExceptionHandler;
import aston.lab.employeeserver.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class EmployeeControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    {
        objectMapper.registerModule(new JavaTimeModule());
    }

    private MockMvc mockMvc;

    @Mock
    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new EmployeeControllerImpl(employeeService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        EmployeeControllerImpl controller = new EmployeeControllerImpl(employeeService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getEmployeeByIdWithValidIdTest() throws Exception {
        UUID employeeId = UUID.randomUUID();

        mockMvc.perform(get("/api/v1.0/employees/" + employeeId)
                .contentType(MediaType.APPLICATION_JSON)).andDo(print()).andExpect(status().isOk());

        verify(employeeService, times(1)).getEmployeeById(employeeId);
    }

    @Test
    void getEmployeeByIdWithInvalidIdTest() throws Exception {
        String employeeId = "invalid-uuid";

        mockMvc.perform(get("/api/v1.0/employees/" + employeeId)
                .contentType(MediaType.APPLICATION_JSON)).andDo(print()).andExpect(status().isBadRequest());

        verify(employeeService, times(0)).getEmployeeById(any());
    }

}
