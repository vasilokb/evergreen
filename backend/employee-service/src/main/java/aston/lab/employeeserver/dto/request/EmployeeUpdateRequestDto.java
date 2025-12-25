package aston.lab.employeeserver.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@Schema(description = "Запрос на обновление данных сотрудника")
public class EmployeeUpdateRequestDto {

    @Valid
    @Schema(description = "Персональные данные")
    private PersonalData personalData;

    @Valid
    @Schema(description = "Данные по ролям")
    private RoleData roleData;

    @Data
    @Builder
    @Schema(description = "Персональные данные сотрудника")
    public static class PersonalData {

        @Schema(description = "Имя")
        @Pattern(regexp = "^[A-ZА-яЁ][a-zа-яё]{0,15}$", message = """
                Некорректное имя. Используйте только кириллицу или латиницу, имя должно начинаться с заглавной буквы
                 и быть не длиннее 15 символов""")
        private String firstName;

        @Schema(description = "Отчество")
        @Pattern(regexp = "^[A-ZА-яЁ][a-zа-яё]{0,15}$", message = """
                Некорректное отчество. Используйте только кириллицу или латиницу, отчество должно начинаться с
                 заглавной буквы и быть не длиннее 15 символов""")
        private String middleName;

        @Schema(description = "Фамилия")
        @Pattern(regexp = "^[A-ZА-яЁ][a-zа-яё]{0,15}$", message = """
                Некорректная фамилия. Используйте только кириллицу или латиницу,
                 фамилия должно начинаться с заглавной буквы и быть не длиннее 15 символов""")
        private String lastName;

        @Schema(description = "Дата рождения")
        private LocalDate birthday;

        @Schema(description = "Дата начала работы")
        private LocalDate startDate;

        @Schema(description = "Дата окончания работы")
        private LocalDate endDate;

        @Schema(description = "ID должности")
        private UUID positionId;

        @Schema(description = "Телефон в международном формате")
        @Pattern(regexp = "^\\d{10,15}$", message = """
                Некорректный формат номера телефона. Укажите номер в международном формате, например: 79123456789.
                 Допустимы только цифры""")
        private String phoneNumber;

        @Schema(description = "Флаг удаления")
        private boolean deleted;

    }

    @Data
    @Builder
    @Schema(description = "Данные по ролям сотрудника")
    public static class RoleData {

        @Schema(description = "Основная роль (ID)")
        private Long mainRole;
        @Schema(description = "Основная роль (ID)")
        private List<Long> additionalRoles;

        @Schema(description = "Email сотрудника")
        @Email(message = """
                Некорректный адрес электронной почты. Разрешены латинские буквы, цифры, точки (не подряд), дефисы
                 и подчеркивания. Адрес должен содержать символ '@' и домен""")
        private String email;

    }

}
