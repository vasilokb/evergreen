package aston.lab.authorizationserver.dto.request;

import aston.lab.authorizationserver.annotation.ValidResetCode;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record ValidateCodeRequestDto(
        @NotNull
        @Email
        String email,

        @NotNull
        @ValidResetCode
        String resetCode
) {

}
