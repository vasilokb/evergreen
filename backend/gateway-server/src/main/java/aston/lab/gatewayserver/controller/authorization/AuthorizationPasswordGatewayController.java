package aston.lab.gatewayserver.controller.authorization;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "AuthorizationController")
public interface AuthorizationPasswordGatewayController {

    @Operation(
            summary = "EP 2.2.10 Восстановление пароля",
            description = "Метод инициирует отправку письма на email с 6-ти значным кодом для смены пароля"
    )
    ResponseEntity<Void> resetPassword(JsonNode resetPasswordRequestJson);

    @Operation(
            summary = "EP 2.2.10 Восстановление пароля",
            description = "Метод позволяет определить, является ли resetCode корректным"
    )
    ResponseEntity<Void> validateCode(JsonNode validateCodeRequestJson);

    @Operation(
            summary = "EP 2.2.10 Восстановление пароля",
            description = "Метод позволяет установить новый пароль, используя resetCode"
    )
    ResponseEntity<Void> setNewPassword(JsonNode setNewPasswordRequestJson);

}
