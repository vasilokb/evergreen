package aston.lab.gatewayserver.controller.authorization;

import aston.lab.gatewayserver.dto.request.authorization.LoginRequestDto;
import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "AuthorizationController")
public interface AuthorizationAuthGatewayController {

    @Operation(
            summary = "EP 2.1.1 Авторизация по логину и паролю",
            description = "Метод позволяет пользователю авторизоваться по логину и паролю")
    ResponseEntity<GatewayResponseDTO> login(String accountIp, String deviceId, String userAgent,
                                             LoginRequestDto loginRequestDto) throws JsonProcessingException;

    @Operation(
            summary = "EP 2.1.2 Выход из аккаунта сотрудника банка",
            description = "Метод позволяет авторизированному пользователю завершить работу с в банковской системой"
    )
    ResponseEntity<Void> logout(String authorizationToken);

}
