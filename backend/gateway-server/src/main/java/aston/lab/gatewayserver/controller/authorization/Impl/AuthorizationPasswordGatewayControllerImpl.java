package aston.lab.gatewayserver.controller.authorization.Impl;

import aston.lab.gatewayserver.controller.authorization.AuthorizationPasswordGatewayController;
import aston.lab.gatewayserver.service.authorization.AuthorizationPasswordGatewayService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/v1.0/recovery")
@RequiredArgsConstructor
public class AuthorizationPasswordGatewayControllerImpl implements AuthorizationPasswordGatewayController {

    private final AuthorizationPasswordGatewayService authorizationPasswordGatewayService;

    @Override
    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@RequestBody JsonNode resetPasswordRequestJson) {

        return authorizationPasswordGatewayService.resetPassword(resetPasswordRequestJson);
    }

    @Override
    @PostMapping("/validate-code")
    public ResponseEntity<Void> validateCode(@RequestBody JsonNode validateCodeRequestJson) {

        return authorizationPasswordGatewayService.validateCode(validateCodeRequestJson);
    }

    @Override
    @PostMapping("/set-new-password")
    public ResponseEntity<Void> setNewPassword(@RequestBody JsonNode setNewPasswordRequestJson) {

        return authorizationPasswordGatewayService.setNewPassword(setNewPasswordRequestJson);
    }

}
