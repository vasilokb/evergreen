package aston.lab.gatewayserver.service.widget;

import aston.lab.gatewayserver.config.feign.calendar.CalendarClient;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class CalendarService {

    private final CalendarClient calendarClient;

    public ResponseEntity<JsonNode> getCalendar() {
        LocalDate now = LocalDate.now();
        int year = now.getYear();
        int month = now.getMonthValue();
        return calendarClient.getCalendar(year, month);
    }

}
