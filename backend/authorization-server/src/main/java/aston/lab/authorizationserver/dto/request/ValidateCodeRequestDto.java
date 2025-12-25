package aston.lab.authorizationserver.dto.request;

import aston.lab.authorizationserver.annotation.ValidResetCode;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ValidateCodeRequestDto {

    @NotNull
    @Email
    private String email;

    @NotNull
    @ValidResetCode
    private String resetCode;

}
