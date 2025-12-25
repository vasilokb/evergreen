package aston.lab.employeeserver.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Данные для обновления сотрудника")
public class UpdateEmployeeDataDto {

    @Schema(description = "Имя сотрудника. Кириллица/латиница, с заглавной буквы, до 15 символов")
    @Pattern(regexp = "^[А-ЯЁA-Z][а-яёa-z]{0,14}$",
            message = "Некорректное имя. Используйте только кириллицу или латиницу," +
                    " Имя должно начинаться с заглавной буквы и быть не длиннее 15 символов")
    private String firstName;

    @Schema(description = "Отчество сотрудника. Кириллица/латиница, с заглавной буквы, до 15 символов")
    @Pattern(regexp = "^[А-ЯЁA-Z][а-яёa-z]{0,14}$",
            message = "Некорректное имя. Используйте только кириллицу или латиницу," +
                    " Отчество должно начинаться с заглавной буквы и быть не длиннее 15 символов")
    private String middleName;

    @Schema(description = "Фамилия сотрудника. Кириллица/латиница, с заглавной буквы, до 15 символов")
    @Pattern(regexp = "^[А-ЯЁA-Z][а-яёa-z]{0,14}$",
            message = "Некорректное имя. Используйте только кириллицу или латиницу," +
                    " Фамилия должна начинаться с заглавной буквы и быть не длиннее 15 символов")
    private String lastName;

    @Schema(description = "Дата рождения сотрудника", example = "1990-01-01")
    private LocalDate birthday;

    @Schema(description = "Адрес электронной почты сотрудника")
    @NotNull
    @Email(message = "Некорректный адрес электронной почты. Разрешены латинские буквы, цифры, точки (не подряд), " +
            "дефисы и подчеркивания. Адрес должен содержать символ \"@\" и домен (например, user@domain.ru).")
    private String email;

    @Schema(description = "Телефон сотрудника в международном формате, только цифры", example = "79123456789")
    @Pattern(regexp = "^\\d{10,15}$",
            message = "Некорректный формат номера телефона. Укажите номер в международном формате," +
                    " например: 79123456789. Допустимы только цифры")
    private String phoneNumber;

}
