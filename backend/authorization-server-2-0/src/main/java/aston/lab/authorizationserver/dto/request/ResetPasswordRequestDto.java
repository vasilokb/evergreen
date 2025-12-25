package aston.lab.authorizationserver.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record ResetPasswordRequestDto(
        @NotNull
        @Email
        String email
) {

}
