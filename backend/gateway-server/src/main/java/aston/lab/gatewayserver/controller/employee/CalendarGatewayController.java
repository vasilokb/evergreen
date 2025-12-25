package aston.lab.gatewayserver.controller.employee;

import aston.lab.gatewayserver.service.widget.CalendarService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gateway")
@RequiredArgsConstructor
public class CalendarGatewayController {

    private final CalendarService calendarService;

    @GetMapping("/calendar")
    public ResponseEntity<JsonNode> getCalendar() {
        return calendarService.getCalendar();
    }

}
