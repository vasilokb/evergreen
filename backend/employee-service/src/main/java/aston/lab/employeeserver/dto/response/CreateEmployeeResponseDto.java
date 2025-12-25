package aston.lab.employeeserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@Schema(name = "CreateEmployeeResponseDto", description = "DTO для ответа при создании сотрудника")
public class CreateEmployeeResponseDto {
    @Schema(description = "Статус операции")
    private String status;
    @Schema(description = "Сообщение", example = "Пользователь успешно зарегистрирован")
    private String message;
    @Schema(description = "UUID сотрудника", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID employeeId;
    //private String photoUrl; //удалено в документации

}