package aston.lab.gatewayserver.controller.authorization;

import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.service.authorization.AuthorizationAccountGatewayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@Tag(name = "AuthorizationController")
public interface AuthorizationAccountGatewayController {

    @Operation(
            summary = "EP 2.2.11.1 Получение всех статусов аккаунтов",
            description = "Этот метод позволяет получить все доступные статусы аккаунтов"
    )
    ResponseEntity<GatewayResponseDTO> getAllStatuses(String authorizationToken);

}
