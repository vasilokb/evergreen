package aston.lab.employeeserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@Schema(description = "Профиль сотрудника")
public class EmployeeProfileResponseDto {

    @Schema(description = "ID сотрудника", example = "b2dcf2e2-6f5f-4ad0-8c6b-7dcf66f85ea0")
    private UUID employeeId;

    @Schema(description = "Имя", example = "Иван")
    private String firstName;

    @Schema(description = "Отчество", example = "Иванович")
    private String middleName;

    @Schema(description = "Фамилия", example = "Иванов")
    private String lastName;

    @Schema(description = "Дата рождения", example = "1990-05-01")
    private LocalDate birthday;

    @Schema(description = "Должность", example = "Менеджер")
    private String position;

    @Schema(description = "Электронная почта", example = "ivanov@example.com")
    private String email;

    @Schema(description = "Номер телефона", example = "79123456789")
    private String phoneNumber;

    @Schema(description = "Основная роль", example = "ROLE_USER")
    private String role;

    @Schema(description = "Дополнительные роли")
    private List<Long> additionalRoles;

    @Schema(description = "Ссылка на фото", example = "https://.../photo.jpg")
    private String photoUri;

}
