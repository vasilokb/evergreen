package aston.lab.authorizationserver.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateEmployeeDataDto {

    @Pattern(regexp = "^[А-ЯЁA-Z][а-яёa-z]{0,14}$",
            message = "Некорректное имя. Используйте только кириллицу или латиницу," +
                    " Имя должно начинаться с заглавной буквы и быть не длиннее 15 символов")
    private String firstName;

    @Pattern(regexp = "^[А-ЯЁA-Z][а-яёa-z]{0,14}$",
            message = "Некорректное имя. Используйте только кириллицу или латиницу," +
                    " Отчество должно начинаться с заглавной буквы и быть не длиннее 15 символов")
    private String middleName;

    @Pattern(regexp = "^[А-ЯЁA-Z][а-яёa-z]{0,14}$",
            message = "Некорректное имя. Используйте только кириллицу или латиницу," +
                    " Фамилия должна начинаться с заглавной буквы и быть не длиннее 15 символов")
    private String lastName;

    private LocalDate birthday;

    @Email(message = "Некорректный адрес электронной почты. Разрешены латинские буквы, цифры, точки (не подряд), " +
            "дефисы и подчеркивания. Адрес должен содержать символ \"@\" и домен (например, user@domain.ru).")
    private String email;

    @Pattern(regexp = "^\\d{10,15}$",
            message = "Некорректный формат номера телефона. Укажите номер в международном формате," +
                    " например: 79123456789. Допустимы только цифры")
    private String phoneNumber;

}