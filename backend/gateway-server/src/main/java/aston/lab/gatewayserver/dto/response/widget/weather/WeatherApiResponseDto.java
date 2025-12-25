package aston.lab.gatewayserver.dto.response.widget.weather;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class WeatherApiResponseDto {

    private Location location;
    private Current current;

    @Data
    public static class Location {

        private String localtime;

    }

    @Data
    public static class Current {

        @JsonProperty("temp_c")
        private double tempC;
        private Condition condition;

    }

    @Data
    public static class Condition {

        private String icon;

    }

}
