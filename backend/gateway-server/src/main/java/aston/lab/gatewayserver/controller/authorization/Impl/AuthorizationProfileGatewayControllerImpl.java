package aston.lab.gatewayserver.controller.authorization.Impl;

import aston.lab.gatewayserver.controller.authorization.AuthorizationProfileGatewayController;
import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.service.authorization.AuthorizationProfileGatewayService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth/v1.0/profile")
@RequiredArgsConstructor
public class AuthorizationProfileGatewayControllerImpl implements AuthorizationProfileGatewayController {

    private final AuthorizationProfileGatewayService authorizationProfileGatewayService;

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<GatewayResponseDTO> getEmployeeProfile(
            @PathVariable("id") UUID id
    ) {

        return authorizationProfileGatewayService.getEmployeeProfile(id);
    }

    @Override
    @PatchMapping("/password")
    public ResponseEntity<Void> changePassword(
            @RequestBody JsonNode changeEmployeePasswordRequestJson
    ) {

        return authorizationProfileGatewayService.changePassword(changeEmployeePasswordRequestJson);
    }

    @Override
    @PatchMapping("/{id}/update")
    public ResponseEntity<Void> sendRequestForUpdate(
            @PathVariable("id") UUID id,
            @RequestBody JsonNode updateEmployeeDataJson
    ) {

        return authorizationProfileGatewayService.sendRequestForUpdate(id, updateEmployeeDataJson);
    }

}
