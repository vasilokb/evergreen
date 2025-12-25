package aston.lab.authorizationserver.dto.request;

import aston.lab.authorizationserver.annotation.ConfirmField;
import aston.lab.authorizationserver.annotation.UniquePassword;
import aston.lab.authorizationserver.annotation.ValidPassword;
import aston.lab.authorizationserver.annotation.ValidResetCode;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@ConfirmField(field = "confirmPassword", fieldToCompare = "newPassword", message = "Пароли должны совпадать")
public class SetNewPasswordRequestDto {

    @NotNull
    @Email
    private String email;

    @NotNull
    @ValidPassword
    @UniquePassword
    private String newPassword;

    @NotNull
    @ValidPassword
    private String confirmPassword;

    @NotNull
    @ValidResetCode
    private String resetCode;

}
