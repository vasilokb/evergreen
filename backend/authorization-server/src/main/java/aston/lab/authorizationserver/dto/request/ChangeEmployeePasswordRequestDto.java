package aston.lab.authorizationserver.dto.request;

import aston.lab.authorizationserver.annotation.ConfirmField;
import aston.lab.authorizationserver.annotation.ValidPassword;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@ConfirmField(field = "confirmPassword", fieldToCompare = "newPassword", message = "Пароли должны совпадать")
public class ChangeEmployeePasswordRequestDto {

    @NotNull
    @ValidPassword
    private String newPassword;

    @NotNull
    private String confirmPassword;

}
