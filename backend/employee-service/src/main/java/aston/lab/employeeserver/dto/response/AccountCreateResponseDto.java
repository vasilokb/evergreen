package aston.lab.employeeserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(name = "AccountCreateResponseDto", description = "DTO для ответа при создании аккаунта")
public record AccountCreateResponseDto(
        @Schema(description = "UUID аккаунта", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID accountId) {

}
