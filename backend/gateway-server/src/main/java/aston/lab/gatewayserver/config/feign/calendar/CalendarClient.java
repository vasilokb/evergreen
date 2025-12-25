package aston.lab.gatewayserver.config.feign.calendar;

import aston.lab.gatewayserver.config.feign.FeignConfig;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "calendar-service",
        url = "${gateway.services.calendar-service.base-url}",
        configuration = FeignConfig.class
)
public interface CalendarClient {

    @GetMapping("/{year}/{month}")
    ResponseEntity<JsonNode> getCalendar(
            @PathVariable("year") Integer year,
            @PathVariable("month") Integer month
    );

}
