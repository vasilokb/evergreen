package aston.lab.gatewayserver.dto;

import lombok.Builder;

@Builder
public record RefreshTokenRequestDto (String refreshToken) {

}
