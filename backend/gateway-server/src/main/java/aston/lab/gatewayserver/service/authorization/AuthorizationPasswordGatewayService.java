package aston.lab.gatewayserver.service.authorization;

import aston.lab.gatewayserver.config.feign.authorization.AuthorizationClient;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorizationPasswordGatewayService {

    private final AuthorizationClient authorizationClient;

    public ResponseEntity<Void> resetPassword(JsonNode resetPasswordRequestJson) {
        authorizationClient.resetPassword(resetPasswordRequestJson);

        return ResponseEntity.ok().build();
    }

    public ResponseEntity<Void> validateCode(JsonNode validateCodeRequestJson) {
        authorizationClient.validateCode(validateCodeRequestJson);

        return ResponseEntity.ok().build();
    }

    public ResponseEntity<Void> setNewPassword(JsonNode setNewPasswordRequestJson) {
        authorizationClient.setNewPassword(setNewPasswordRequestJson);

        return ResponseEntity.ok().build();
    }

}
