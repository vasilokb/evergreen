package aston.lab.gatewayserver.controller.employee;

import aston.lab.gatewayserver.service.widget.CalendarService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Интеграционные тесты для CalendarGatewayController")
public class CalendarGatewayControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private CalendarService calendarService;
    @Autowired
    private ObjectMapper objectMapper;

    @Nested
    @DisplayName("Метод getCalendar")
    class GetCalendar {

        @Test
        @DisplayName("возвращает Ok, когда сервис отвечает корректно")
        void returnsOk_whenServiceRespondsSuccessfully() throws Exception {
            // given
            JsonNode json = objectMapper.readTree("""
                    {
                      "year": 2025,
                      "month": {
                        "id": 0,
                        "name": "January",
                        "workingDays": 17,
                        "notWorkingDays": 14,
                        "shortDays": 0,
                        "workingHours": 136
                      },
                      "status": 200
                    }
                    """);

            when(calendarService.getCalendar()).thenReturn(new ResponseEntity<>(json, HttpStatus.OK));

            // when / then
            mockMvc.perform(get("/api/gateway/calendar")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.year").value(2025))
                    .andExpect(jsonPath("$.month.name").value("January"))
                    .andExpect(jsonPath("$.month.workingDays").value(17));
        }

        @Test
        @DisplayName("возвращает 500, когда сервис кидает исключение")
        void returnsServerError_whenServiceThrowsException() throws Exception {
            // given
            when(calendarService.getCalendar())
                    .thenThrow(new RuntimeException("Service unavailable"));

            // when / then
            mockMvc.perform(get("/api/gateway/calendar")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().is5xxServerError());
        }

    }

}
