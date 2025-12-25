package aston.lab.limitserver.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

public class HealthCheckControllerTest extends AbstractMvcTest {

    @Nested
    @DisplayName("Вызов метода getHealthCheck")
    class getHealthCheck {
        @Test
        @DisplayName("Проверяет доступ к сервису LoanDeal")
        public void returnsOk() throws Exception {
            mockMvc.perform(get("/api/v1.0/limit/health-check"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.check").isBoolean())
                    .andExpect(jsonPath("$.check").value(true));
        }
    }
}
