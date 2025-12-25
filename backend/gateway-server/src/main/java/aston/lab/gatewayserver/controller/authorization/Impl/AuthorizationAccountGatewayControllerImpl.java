package aston.lab.gatewayserver.controller.authorization.Impl;

import aston.lab.gatewayserver.controller.authorization.AuthorizationAccountGatewayController;
import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.service.authorization.AuthorizationAccountGatewayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/v1.0/account")
@RequiredArgsConstructor
public class AuthorizationAccountGatewayControllerImpl implements AuthorizationAccountGatewayController {

    private final AuthorizationAccountGatewayService authorizationAccountGatewayService;

    @Override
    @GetMapping("/statuses")
    public ResponseEntity<GatewayResponseDTO> getAllStatuses(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationToken
    ) {

        return authorizationAccountGatewayService.getAllStatuses(authorizationToken);
    }

}
