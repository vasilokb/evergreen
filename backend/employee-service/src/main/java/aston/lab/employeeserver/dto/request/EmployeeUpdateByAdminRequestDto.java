package aston.lab.employeeserver.dto.request;

import aston.lab.employeeserver.annotation.ValidPhotoFile;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;

@Data
@Schema(description = "Обновление данных сотрудника администратором")
public class EmployeeUpdateByAdminRequestDto {

    private final String REGEX_FOR_NAME = "^[А-ЯЁA-Z][а-яёa-z]{0,14}$";
    private final String MESSAGE_IF_NAME_IS_INCORRECT = "Некорректное имя. Используйте только кириллицу или латиницу," +
            " Имя должно начинаться с заглавной буквы и быть не длиннее 15 символов";

    @Schema(description = "Имя (обязательно)")
    @NotNull(message = "Поле 'Имя' обязательно для заполнения")
    @Pattern(regexp = REGEX_FOR_NAME,
            message = MESSAGE_IF_NAME_IS_INCORRECT)
    private String firstName;

    @Schema(description = "Отчество (обязательно)")
    @NotNull(message = "Поле 'Отчество' обязательно для заполнения")
    @Pattern(regexp = REGEX_FOR_NAME,
            message = MESSAGE_IF_NAME_IS_INCORRECT)
    private String middleName;

    @Schema(description = "Фамилия (обязательно)")
    @NotNull(message = "Поле 'Фамилия' обязательно для заполнения")
    @Pattern(regexp = REGEX_FOR_NAME,
            message = MESSAGE_IF_NAME_IS_INCORRECT)
    private String lastName;

    @Schema(description = "Дата рождения")
    private LocalDate birthday;

    @Schema(description = "Email (обязательно)")
    @Email
    @NotNull(message = "Email не может быть пустым")
    private String email;

    @Schema(description = "Телефон (обязательно)", example = "79123456789")
    @NotNull(message = "Поле 'Телефон' обязательно для заполнения")
    @Pattern(regexp = "^\\d{10,15}$",
            message = "Некорректный формат номера телефона. Укажите номер в международном формате," +
                    " например: 79123456789. Допустимы только цифры")
    private String phoneNumber;

    @Schema(description = "Фотография сотрудника")
    @NotNull
    @ValidPhotoFile
    private MultipartFile photo;

}