package aston.lab.gatewayserver.dto.response.fns;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import java.util.List;

@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record ClientDataByInnResponseDto(

        List<Item> items
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(

            @JsonProperty("ЮЛ")
            UlData UL
    ) {

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UlData(

            @JsonProperty("НаимСокрЮЛ")
            String shortName,

            @JsonProperty("НаимПолнЮЛ")
            String fullName,

            @JsonProperty("Адрес")
            Address address
    ) {

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Address(

            @JsonProperty("АдресПолн")
            String fullAddress
    ) {

    }

}
