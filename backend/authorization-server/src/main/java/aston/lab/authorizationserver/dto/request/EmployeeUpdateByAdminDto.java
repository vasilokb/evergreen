package aston.lab.authorizationserver.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeUpdateByAdminDto {

    @Valid
    private PersonalData personalData;

    @Valid
    private RoleData roleData;

    @Data
    @Builder
    public static class PersonalData {

        @Pattern(regexp = "^[A-ZА-яЁ][a-zа-яё]{0,15}$", message = """
                Некорректное имя. Используйте только кириллицу или латиницу, имя должно начинаться с заглавной буквы
                 и быть не длиннее 15 символов""")
        private String firstName;

        @Pattern(regexp = "^[A-ZА-яЁ][a-zа-яё]{0,15}$", message = """
                Некорректное отчество. Используйте только кириллицу или латиницу, отчество должно начинаться с
                 заглавной буквы и быть не длиннее 15 символов""")
        private String middleName;

        @Pattern(regexp = "^[A-ZА-яЁ][a-zа-яё]{0,15}$", message = """
                Некорректная фамилия. Используйте только кириллицу или латиницу,
                 фамилия должно начинаться с заглавной буквы и быть не длиннее 15 символов""")
        private String lastName;

        private LocalDate birthday;

        private LocalDate startDate;
        private LocalDate endDate;

        private UUID positionId;

        @Pattern(regexp = "^\\d{10,15}$", message = """
                Некорректный формат номера телефона. Укажите номер в международном формате, например: 79123456789.
                 Допустимы только цифры""")
        private String number;
        private Boolean isDeleted;

    }

    @Data
    @Builder
    public static class RoleData {

        private String mainRole;
        private Set<String> additionalRoles;

        @Email(message = """
                Некорректный адрес электронной почты. Разрешены латинские буквы, цифры, точки (не подряд), дефисы
                 и подчеркивания. Адрес должен содержать символ '@' и домен""")
        private String email;

    }

}
