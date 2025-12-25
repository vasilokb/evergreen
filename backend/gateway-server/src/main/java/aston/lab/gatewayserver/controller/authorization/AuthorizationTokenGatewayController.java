package aston.lab.gatewayserver.controller.authorization;

import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "AuthorizationController")
public interface AuthorizationTokenGatewayController {

    @Operation(
            summary = "Метод проверки access token-а",
            description = "Метод позволяет определить, является ли текущий accessToken актуальным"
    )
    ResponseEntity<GatewayResponseDTO> validateToken(JsonNode validateTokenRequestJson);

    @Operation(
            summary = "Метод обновления access token-а",
            description = "Метод позволяет получить данные для аутентификации по refreshToken-у"
    )
    ResponseEntity<GatewayResponseDTO> refreshToken(JsonNode refreshTokenJson);

}
