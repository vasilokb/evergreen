package aston.lab.employeeserver.dto.request;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "CreateEmployeeRequestDto", description = "DTO для создания нового сотрудника")
public class CreateEmployeeRequestDto {

    @NotNull
    @Schema(description = "Имя сотрудника", example = "Иван")
    private String firstName;

    @Schema(description = "Отчество сотрудника", example = "Иванович")
    private String middleName;

    @NotNull
    @Schema(description = "Фамилия сотрудника", example = "Иванов")
    private String lastName;

    @NotNull
    @Schema(description = "Дата рождения сотрудника", example = "1991-11-11", type = "string", format = "date")
    private String birthday;

    @NotNull
    @Schema(description = "Дата начала работы сотрудника", example = "2023-01-01", type = "string", format = "date")
    private String startDate;

    @NotNull
    @Schema(description = "ID позиции сотрудника", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID positionId;

    @NotNull
    @Schema(description = "ID менеджера сотрудника", example = "550e8400-e29b-41d4-a716-446655440001")
    private UUID managerId;

    @Email
    @NotNull(message = "Email не может быть пустым")
    @Schema(description = "Email сотрудника", example = "ivan.ivanov@example.com")
    private String email;

    @NotNull
    @Schema(description = "Контактный телефон сотрудника", example = "79123456789")
    private String phoneNumber;

    @NotNull
    @Schema(description = "Серия паспорта", example = "1234")
    private String series;

    @NotNull
    @Schema(description = "Номер паспорта", example = "567890")
    private String numberPass;

    @NotNull
    @Schema(description = "Кем выдан паспорт", example = "ОВД города Москвы")
    private String issuedBy;

    @NotNull
    @Schema(description = "Код подразделения, выдавшего паспорт", example = "770-001")
    private String divisionCode;

    @NotNull
    @Schema(description = "Адрес регистрации", example = "г. Санкт-Петербург, ул. Рубинштейна, д. 1")
    private String registrationAddress;

    @NotNull
    @Schema(description = "Дата выдачи паспорта", example = "2010-05-15", type = "string", format = "date")
    private LocalDate passIssuedOn;

    @NotNull
    @Schema(description = "Основная роль сотрудника", example = "1")
    private Long mainRole;

    @JsonSetter(contentNulls = Nulls.SKIP)
    @Builder.Default
    @Schema(description = "Дополнительные роли сотрудника", example = "[2, 3]")
    private List<Long> additionalRoles = new ArrayList<>();

    @NotNull(message = "Account ID не может быть пустым")
    @Schema(description = "ID аккаунта сотрудника", example = "550e8400-e29b-41d4-a716-446655440002")
    private UUID accountId;

}
