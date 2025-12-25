package aston.lab.gatewayserver.dto.request.authorization;

import lombok.Builder;

@Builder
public record LoginRequestDto(String login, String password) {

}
