package aston.lab.authorizationserver.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResetPasswordRequestDto {

    @NotNull
    @Email
    private String email;

}
