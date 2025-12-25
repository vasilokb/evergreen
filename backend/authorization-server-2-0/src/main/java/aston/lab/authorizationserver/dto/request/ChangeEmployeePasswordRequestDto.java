package aston.lab.authorizationserver.dto.request;

import aston.lab.authorizationserver.annotation.ConfirmField;
import aston.lab.authorizationserver.annotation.ValidPassword;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
@ConfirmField(field = "confirmPassword", fieldToCompare = "newPassword", message = "Пароли должны совпадать")
public record ChangeEmployeePasswordRequestDto(
        @NotNull
        @ValidPassword
        String newPassword,
        @NotNull
        String confirmPassword
){}