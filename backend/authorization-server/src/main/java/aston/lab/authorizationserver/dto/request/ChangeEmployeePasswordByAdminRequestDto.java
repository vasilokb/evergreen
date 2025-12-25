package aston.lab.authorizationserver.dto.request;

import aston.lab.authorizationserver.annotation.ConfirmField;
import aston.lab.authorizationserver.annotation.ValidPassword;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@ConfirmField(field = "confirmPassword", fieldToCompare = "newPassword", message = "Пароли должны совпадать")
public record ChangeEmployeePasswordByAdminRequestDto(
        @ValidPassword @NotEmpty @NotNull String newPassword,
        @NotEmpty @NotNull String confirmPassword) {

}
