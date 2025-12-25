package aston.lab.clientserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientPageResponseDto {

    @Schema(description = "Id клиента", example = "ea85e170-3aac-421f-b72d-9a51e5d437b2")
    private UUID clientId;

    @NotNull(message = "ИНН клиента не может быть null")
    @NotBlank(message = "ИНН клиента не может быть пустым")
    @Schema(description = "ИНН клиента", example = "6321323773")
    private String inn;

    @NotNull(message = "ОГРН клиента не может быть null")
    @NotBlank(message = "ОГРН клиента не может быть пустым")
    @Schema(description = "ОГРН Клиента", example = "1136320021200")
    private String ogrn;

    @NotNull(message = "Имя клиента не может быть null")
    @NotBlank(message = "Имя клиента не может быть пустым")
    @Schema(description = "Сокращенное имя клиента", example = "ООО ИТекстиль")
    private String nameClient;

    @NotNull(message = "Статус активности не может быть null")
    @Schema(description = "Активен/Неактивен", example = "true")
    private Boolean isActive;

}