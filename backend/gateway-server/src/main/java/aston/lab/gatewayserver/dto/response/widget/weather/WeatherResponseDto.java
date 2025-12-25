package aston.lab.gatewayserver.dto.response.widget.weather;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeatherResponseDto {

    private String localtime;
    @JsonProperty("temp_c")
    private double tempC;
    private Condition condition;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Condition {

        private String icon;

    }

}
