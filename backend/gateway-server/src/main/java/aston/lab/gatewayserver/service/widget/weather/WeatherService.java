package aston.lab.gatewayserver.service.widget.weather;

import aston.lab.gatewayserver.config.weather.WeatherApiProperties;
import aston.lab.gatewayserver.dto.response.widget.weather.WeatherApiResponseDto;
import aston.lab.gatewayserver.dto.response.widget.weather.WeatherResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class WeatherService {

    private final RestTemplate restTemplate;
    private final WeatherApiProperties weatherApiProperties;

    public WeatherResponseDto getWeatherByCity(String city) {
        String url = UriComponentsBuilder.fromHttpUrl(weatherApiProperties.getUrl())
                .queryParam("key", weatherApiProperties.getKey())
                .queryParam("q", city)
                .toUriString();
        return createWeatherResponse(restTemplate.getForObject(url, WeatherApiResponseDto.class));
    }

    private WeatherResponseDto createWeatherResponse(WeatherApiResponseDto apiResponse) {
        validateWeatherApiResponse(apiResponse);
        return new WeatherResponseDto(
                apiResponse.getLocation().getLocaltime(),
                apiResponse.getCurrent().getTempC(),
                new WeatherResponseDto.Condition(
                        apiResponse.getCurrent().getCondition().getIcon()
                )
        );
    }

    private void validateWeatherApiResponse(WeatherApiResponseDto apiResponse) {
        if (apiResponse == null || apiResponse.getLocation() == null || apiResponse.getCurrent() == null) {
            throw new RuntimeException("Некорректный ответ от WeatherAPI");
        }
    }

}
