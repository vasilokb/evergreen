package aston.lab.employeeserver.dto;

import aston.lab.employeeserver.data.constant.AccountStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import java.util.List;
import java.util.UUID;

@Builder
@Schema(description = "Учётная запись")
public record AccountDto(
        @Schema(description = "ID аккаунта", example = "b2dcf2e2-6f5f-4ad0-8c6b-7dcf66f85ea0") UUID accountId,
        @Schema(description = "Email", example = "ivanov@example.com") String email,
        @Schema(description = "Основная роль", example = "1") Long roleId,
        @Schema(description = "Дополнительные роли") List<Long> additionalRoles,
        @Schema(description = "Статус аккаунта") AccountStatus status) {
}
