package aston.lab.gatewayserver.config.weather;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "weatherapi")
public class WeatherApiProperties {

    private String key;
    private String url;

}
