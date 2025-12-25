package aston.lab.authorizationserver.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ValidateTokenRequestDto {

    @NotNull
    private String accessToken;

}
