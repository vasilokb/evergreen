package aston.lab.gatewayserver.controller.widget.weather;

import aston.lab.gatewayserver.dto.response.widget.weather.WeatherResponseDto;
import aston.lab.gatewayserver.service.widget.weather.WeatherService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gateway/weather")
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherService weatherService;

    @GetMapping
    public ResponseEntity<WeatherResponseDto> getWeather(@RequestParam String q) {
        return ResponseEntity.ok(weatherService.getWeatherByCity(q));
    }

}
