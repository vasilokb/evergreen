package aston.lab.authorizationserver.dto.request;

import aston.lab.authorizationserver.annotation.ConfirmField;
import aston.lab.authorizationserver.annotation.UniquePassword;
import aston.lab.authorizationserver.annotation.ValidPassword;
import aston.lab.authorizationserver.annotation.ValidResetCode;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
@ConfirmField(field = "confirmPassword", fieldToCompare = "newPassword", message = "Пароли должны совпадать")
public record SetNewPasswordRequestDto(
        @NotNull
        @Email
        String email,

        @NotNull
        @ValidPassword
        @UniquePassword
        String newPassword,

        @NotNull
        @ValidPassword
        String confirmPassword,

        @NotNull
        @ValidResetCode
        String resetCode
) {

}
