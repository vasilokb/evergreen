package aston.lab.employeeserver.dto.response;

import aston.lab.employeeserver.data.constant.AccountStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@Schema(name = "AccountResponseDto", description = "DTO для информации об аккаунте сотрудника")
public class AccountResponseDto {

    @Schema(description = "UUID сотрудника", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID employeeId;

    @Schema(description = "Email сотрудника", example = "ivanov@example.com")
    private String email;

    @Schema(description = "Основная роль", example = "1")
    private Long roleId;

    @Schema(description = "Дополнительные роли")
    private List<Long> additionalRoles;

    @Schema(description = "Статус аккаунта")
    private AccountStatus status;
}
