package aston.lab.gatewayserver.controller.authorization;

import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "AuthorizationController")
public interface AuthorizationRoleGatewayController {


    @Operation(
            summary = "EP 2.0 Получение списка ролей",
            description = "Получение списка ролей для отображения в выпадающем списке"
    )
    ResponseEntity<GatewayResponseDTO> getAllRoles();

}
