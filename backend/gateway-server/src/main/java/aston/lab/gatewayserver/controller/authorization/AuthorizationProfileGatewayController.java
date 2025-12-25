package aston.lab.gatewayserver.controller.authorization;

import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

@Tag(name = "AuthorizationController")
public interface AuthorizationProfileGatewayController {

    @Operation(
            summary = "EP 2.2.6. Получение данных профиля сотрудника",
            description = "Возвращает данные профиля сотрудника по его employeeId"
    )
    ResponseEntity<GatewayResponseDTO> getEmployeeProfile(UUID id);

    @Operation(
            summary = "EP 2.2.9 Смена пароля от аккаунта сотрудника",
            description = "Данный метод позволяет авторизованному пользователю сменить пароля от аккаунта сотрудника"
    )
    ResponseEntity<Void> changePassword(JsonNode changeEmployeePasswordRequestJson);


    @Operation(
            summary = "EP 2.2.5 Запрос на редактирование профиля сотрудника через администратора",
            description = "Метод создаёт заявку на изменения данных сотрудника"
    )
    ResponseEntity<Void> sendRequestForUpdate(UUID id, JsonNode updateEmployeeDataJson);

}
