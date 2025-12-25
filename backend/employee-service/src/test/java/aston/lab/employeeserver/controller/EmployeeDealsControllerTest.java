package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.controller.impl.EmployeeDealsControllerImpl;
import aston.lab.employeeserver.dto.LoanDealsWidgetDto;
import aston.lab.employeeserver.dto.response.EmployeeDealsWidgetResponseDto;
import aston.lab.employeeserver.service.EmployeeDealsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class EmployeeDealsControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private EmployeeDealsService employeeDealsService;

    @BeforeEach
    void setUp() {
        EmployeeDealsControllerImpl controller = new EmployeeDealsControllerImpl(employeeDealsService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("возвращает DTO с данными")
    void testGetDealsWidget() throws Exception {
        EmployeeDealsWidgetResponseDto mockResponse = new EmployeeDealsWidgetResponseDto();
        mockResponse.setUnderApprovalCount(1);
        mockResponse.setErrorCount(1);
        mockResponse.setDeals(List.of(
                LoanDealsWidgetDto.builder().creditNumber("55555").status("UNDER_APPROVAL").build(),
                LoanDealsWidgetDto.builder().creditNumber("66666").status("ERROR").build()
        ));

        when(employeeDealsService.getDealsWidget(anyString())).thenReturn(mockResponse);

        mockMvc.perform(get("/api/v1.0/employee/deals")
                        .param("innClient", "3664069315")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(mockResponse)));
    }

}
