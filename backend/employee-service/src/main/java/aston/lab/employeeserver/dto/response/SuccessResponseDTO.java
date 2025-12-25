package aston.lab.employeeserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Успешный ответ")
public record SuccessResponseDTO(
        @Schema(description = "Сообщение", example = "Операция выполнена успешно") String message) {

}
