package aston.lab.authorizationserver.controller.integration;

import aston.lab.authorizationserver.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(roles = "ADMIN")
public class EmployeeControllerTest {

    private static final String URL_PATCH_PASSWORD_BY_ADMIN = "/api/auth/v1.0/employees/%s";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeService employeeService;

    @TestConfiguration
    static class MockConfig {

        @Bean
        public EmployeeService employeeService() {
            return Mockito.mock(EmployeeService.class);
        }

    }

    @Test
    void updatePasswordByAdminReturnOkWhenValidRequest() throws Exception {

        String validBody = """
                {
                    "newPassword": "Asfef!434t@",
                    "confirmPassword": "Asfef!434t@"
                }
                """;

        UUID employeeId = UUID.randomUUID();

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        patch(String.format(URL_PATCH_PASSWORD_BY_ADMIN, employeeId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isOk());

        verify(employeeService, times(1)).changeEmployeePasswordByAdmin(eq(employeeId), any());
    }

}
