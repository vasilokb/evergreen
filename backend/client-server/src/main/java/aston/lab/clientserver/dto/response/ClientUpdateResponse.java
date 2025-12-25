package aston.lab.clientserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record ClientUpdateResponse(

        @Schema(description = "Сообщение кода ответа", example = "Клиент успешно изменен")
        String message

) {
}
