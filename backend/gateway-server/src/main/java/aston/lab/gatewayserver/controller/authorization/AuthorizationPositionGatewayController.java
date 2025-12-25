package aston.lab.gatewayserver.controller.authorization;

import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "AuthorizationController")
public interface AuthorizationPositionGatewayController {


    @Operation(
            summary = "EP 2.2.1.2 Получение списка должностей",
            description = "Получение списка должностей для отображения в выпадающем списке"
    )
    ResponseEntity<GatewayResponseDTO> getAllPositions();

}
