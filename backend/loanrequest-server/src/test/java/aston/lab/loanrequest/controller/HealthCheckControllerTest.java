package aston.lab.loanrequest.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.loanrequest.dto.HealthCheckDto;
import aston.lab.loanrequest.integration.limit.feign.LimitFeignClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HealthCheckController.class)
class HealthCheckControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LimitFeignClient limitFeignClient;

    @Nested
    @DisplayName("Тесты для метода health-check")
    class HealthCheck {

        @Test
        void testHealthWithoutCheck() throws Exception {
            mockMvc.perform(get("/api/v1.0/loan-request/health-check"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.check").value(true));
        }

        @Test
        void testHealthWithCheckSuccess() throws Exception {
            when(limitFeignClient.getLimit(false)).thenReturn(new HealthCheckDto(true));

            mockMvc.perform(get("/api/v1.0/loan-request/health-check").param("check", "true"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.check").value(true));

            verify(limitFeignClient).getLimit(false);
        }

        @Test
        void testHealthWithCheckFailed() throws Exception {
            when(limitFeignClient.getLimit(false)).thenThrow(new RuntimeException());

            mockMvc.perform(get("/api/v1.0/loan-request/health-check").param("check", "true"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.check").value(false));

            verify(limitFeignClient).getLimit(false);
        }
    }
}
