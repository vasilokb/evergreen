package aston.lab.authorizationserver.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class AuthResponseWithTokens {

    private AuthResponseDto authResponseDto;

    private String accessToken;

    private String refreshToken;

}

