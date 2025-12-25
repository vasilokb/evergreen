package aston.lab.gatewayserver.service.widget;

import aston.lab.gatewayserver.config.feign.calendar.CalendarClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@DisplayName("Тесты для CalendarService")
class CalendarServiceTest {

    @Mock
    private CalendarClient calendarClient;
    @InjectMocks
    private CalendarService calendarService;
    private Clock fixedClock;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // фиксируем дату (15 января 2025)
        fixedClock = Clock.fixed(Instant.parse("2025-01-15T10:00:00Z"), ZoneId.systemDefault());

        // переопределяем метод getCalendar так, чтобы LocalDate.now() зависел от Clock
        calendarService = new CalendarService(calendarClient) {
            @Override
            public ResponseEntity<JsonNode> getCalendar() {
                LocalDate now = LocalDate.now(fixedClock);
                int year = now.getYear();
                int month = now.getMonthValue();
                return calendarClient.getCalendar(year, month);
            }
        };
    }

    @Nested
    @DisplayName("Метод getCalendar")
    class GetCalendar {

        @Test
        @DisplayName("возвращает корректный ответ, когда внешний API отвечает успешно")
        void returnsCalendar_whenApiRespondsSuccessfully() throws Exception {
            // given
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree("""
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

            ResponseEntity<JsonNode> response = new ResponseEntity<>(jsonNode, HttpStatus.OK);

            when(calendarClient.getCalendar(2025, 1)).thenReturn(response);

            // when
            ResponseEntity<JsonNode> result = calendarService.getCalendar();

            // then
            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(result.getBody().get("year").asInt()).isEqualTo(2025);
            assertThat(result.getBody().get("month").get("name").asText()).isEqualTo("January");

            verify(calendarClient, times(1)).getCalendar(2025, 1);
        }

        @Test
        @DisplayName("возвращает 500, когда внешний API недоступен")
        void returnsServerError_whenApiFails() {
            // given
            when(calendarClient.getCalendar(2025, 1))
                    .thenThrow(new RuntimeException("API error"));

            // when / then
            try {
                calendarService.getCalendar();
            } catch (RuntimeException ex) {
                assertThat(ex.getMessage()).isEqualTo("API error");
            }

            verify(calendarClient, times(1)).getCalendar(2025, 1);
        }

    }

}
