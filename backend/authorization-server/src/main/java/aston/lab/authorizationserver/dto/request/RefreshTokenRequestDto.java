package aston.lab.authorizationserver.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RefreshTokenRequestDto {

    @NotNull
    private String refreshToken;

}
