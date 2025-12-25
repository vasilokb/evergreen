package aston.lab.gatewayserver.dto.response.authorization;

import java.util.UUID;

public record AuthResponseDto(String accessToken, String refreshToken,
                              String expires, UUID employeeId, String role) {

}
