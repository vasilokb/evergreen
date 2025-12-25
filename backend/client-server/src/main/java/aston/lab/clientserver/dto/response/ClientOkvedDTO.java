package aston.lab.clientserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public record ClientOkvedDTO(

        @Schema(description = "Уникальный идентификатор", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID id,

        @Schema(description = "Код ОКВЭД", example = "01.13.6")
        String code,

        @Schema(description = "Расшифровка кода ОКВЭД", example = "Выращивание грибов и трюфелей")
        String name

) {

}