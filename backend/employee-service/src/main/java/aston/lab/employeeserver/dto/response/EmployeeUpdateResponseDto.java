package aston.lab.employeeserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ответ с обновлёнными данными сотрудника")
public class EmployeeUpdateResponseDto {

    @Schema(description = "Сообщение об операции", example = "Сотрудник успешно обновлён")
    private String message;

    @Schema(description = "Обновлённые данные сотрудника")
    private EmployeeUpdateDto employeeUpdateDto;

    @Data
    @Builder
    @Schema(description = "Обновлённые данные сотрудника")
    public static class EmployeeUpdateDto {

        @Schema(description = "Идентификатор сотрудника", example = "b2dcf2e2-6f5f-4ad0-8c6b-7dcf66f85ea0")
        private UUID id;

        @Schema(description = "Имя", example = "Иван")
        private String firstName;

        @Schema(description = "Отчество", example = "Иванович")
        private String middleName;

        @Schema(description = "Фамилия", example = "Иванов")
        private String lastName;

        @Schema(description = "Дата рождения", example = "1990-05-01")
        private LocalDate birthday;

        @Schema(description = "Дата начала работы", example = "2022-01-15")
        private LocalDate startDate;

        @Schema(description = "Дата окончания работы", example = "2025-01-15")
        private LocalDate endDate;

        @Schema(description = "Идентификатор должности", example = "82cbfb42-bfb8-4be1-9a52-df0c8aa25f38")
        private UUID positionId;

        @Schema(description = "Номер телефона", example = "79123456789")
        private String phoneNumber;

        @Schema(description = "Фото сотрудника в байтах")
        private byte[] file;

        @Schema(description = "Электронная почта", example = "ivanov@example.com")
        private String email;

        @Schema(description = "Основная роль", example = "1")
        private Long mainRole;

        @Schema(description = "Дополнительные роли")
        private List<Long> additionalRoles;

        @Schema(description = "Флаг удаления записи", example = "false")
        private boolean deleted;

    }

}
