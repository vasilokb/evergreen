package aston.lab.clientserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder;


import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClientRepresentativeDto {

    @Schema(description = "Идентификатор представителя клиента", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Полное имя представителя клиента", example = "Коломин Кирилл Вадимович")
    private String fullName;

    @Schema(description = "Должность представителя клиента", example = "Генеральный директор")
    private String jobTitle;

    @Schema(description = "Email представителя клиента", example = "abc@gmail.com")
    private String email;

}