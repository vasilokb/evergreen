package aston.lab.employeeserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@Schema(name = "EmployeeByIdResponseDto", description = "DTO для получения информации о сотруднике по ID")
public class EmployeeByIdResponseDto {

    @Schema(description = "Фамилия сотрудника", example = "Иванов")
    private String lastName;

    @Schema(description = "Имя сотрудника", example = "Иван")
    private String firstName;

    @Schema(description = "Отчество сотрудника", example = "Иванович")
    private String middleName;

    @Schema(description = "Дата рождения", example = "1990-01-01")
    private LocalDate birthday;

    @Schema(description = "Электронная почта", example = "ivanov@example.com")
    private String email;

    @Schema(description = "Телефон", example = "79123456789")
    private String phoneNumber;

    @Schema(description = "Ссылка на фото сотрудника", example = "/photos/ivanov.jpg")
    private String photoUri;

    @Schema(description = "UUID сотрудника", example = "550e8400-e29b-41d4-a716-446655440000")
    private String employeeId;

    @Schema(description = "Дата начала работы", example = "2020-01-01")
    private LocalDate startDate;

    @Schema(description = "Дата окончания работы", example = "2025-01-01")
    private LocalDate endDate;

    @Schema(description = "Должность сотрудника", example = "Менеджер")
    private String position;

    @Schema(description = "Флаг удаления", example = "false")
    private boolean deleted;

    @Schema(description = "Статус аккаунта", example = "ACTIVE")
    private String status;

    @Schema(description = "Роли сотрудника", example = "[\"ADMIN\", \"MANAGER\"]")
    private List<String> roles;

}
