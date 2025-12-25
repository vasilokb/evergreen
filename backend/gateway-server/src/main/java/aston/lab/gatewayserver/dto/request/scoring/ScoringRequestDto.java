package aston.lab.gatewayserver.dto.request.scoring;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record ScoringRequestDto(

        @NotBlank(message = "Полное название организации обязателен для ввода")
        @JsonProperty("full_name_client")
        String fullNameClient,

        @NotBlank(message = "Юридический адрес организации обязателен для ввода")
        @JsonProperty("address_legal")
        String addressLegal,

        @NotBlank(message = "ОГРН обязателен для ввода")
        @JsonProperty("ogrn")
        String ogrn,

        @NotBlank(message = "ИНН обязателен для ввода")
        @JsonProperty("inn")
        String inn,

        @NotBlank(message = "ФИО генерального директора для ввода")
        @JsonProperty("full_name")
        String fullName,

        @NotBlank(message = "Телефон обязателен для ввода")
        @JsonProperty("number")
        String number
) {

}
