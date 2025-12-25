package aston.lab.employeeserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data
@Builder
@Schema(name = "EmployeeResponseDto", description = "DTO для краткой информации о сотруднике")
public class EmployeeResponseDto {

    @Schema(description = "UUID сотрудника", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID employeeId;

    @Schema(description = "Имя сотрудника", example = "Иван")
    private String firstName;

    @Schema(description = "Отчество сотрудника", example = "Иванович")
    private String middleName;

    @Schema(description = "Фамилия сотрудника", example = "Иванов")
    private String lastName;

    @Schema(description = "Email сотрудника", example = "ivanov@example.com")
    private String email;

    @Schema(description = "Телефон сотрудника", example = "79123456789")
    private String phoneNumber;

    @Schema(description = "Основная роль", example = "ADMIN")
    private String role;

    @Schema(description = "Статус аккаунта", example = "ACTIVE")
    private String status;

}
