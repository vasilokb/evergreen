package aston.lab.gatewayserver.controller.authorization.Impl;

import aston.lab.gatewayserver.constant.CustomHttpHeaders;
import aston.lab.gatewayserver.controller.authorization.AuthorizationAuthGatewayController;
import aston.lab.gatewayserver.dto.request.authorization.LoginRequestDto;
import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.service.authorization.AuthorizationAuthGatewayService;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/v1.0")
@RequiredArgsConstructor
public class AuthorizationAuthGatewayControllerImpl implements AuthorizationAuthGatewayController {

    private final AuthorizationAuthGatewayService authorizationAuthGatewayService;

    @Override
    @PostMapping("/login")
    public ResponseEntity<GatewayResponseDTO> login(
            @RequestHeader(name = CustomHttpHeaders.X_ACCOUNT_IP) String accountIp,
            @RequestHeader(name = CustomHttpHeaders.X_DEVICE_ID) String deviceId,
            @RequestHeader(name = HttpHeaders.USER_AGENT) String userAgent,
            @RequestBody LoginRequestDto loginRequestDto) throws JsonProcessingException {

        return authorizationAuthGatewayService
                .login(accountIp, deviceId, userAgent, loginRequestDto);
    }

    @Override
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationToken) {

        return authorizationAuthGatewayService.logout(authorizationToken);
    }

}
