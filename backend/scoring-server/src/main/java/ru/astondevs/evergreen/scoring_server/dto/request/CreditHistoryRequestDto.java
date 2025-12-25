package ru.astondevs.evergreen.scoring_server.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record CreditHistoryRequestDto(

        @NotBlank(message = "Полное название организации обязателен для ввода")
        String fullNameClient,

        @NotBlank(message = "Юридический адрес организации обязателен для ввода")
        String addressLegal,

        @NotBlank(message = "ОГРН обязателен для ввода")
        String ogrn,

        @NotBlank(message = "ИНН обязателен для ввода")
        String inn,

        @NotBlank(message = "ФИО генерального директора для ввода")
        String fullName,

        @NotBlank(message = "Телефон обязателен для ввода")
        String number) {

}
