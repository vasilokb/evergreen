package aston.lab.gatewayserver.controller.authorization.Impl;

import aston.lab.gatewayserver.controller.authorization.AuthorizationEmployeeGatewayController;
import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.service.authorization.AuthorizationEmployeeGatewayService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth/v1.0/employees")
@RequiredArgsConstructor
public class AuthorizationEmployeeGatewayControllerImpl implements AuthorizationEmployeeGatewayController {

    private final AuthorizationEmployeeGatewayService authorizationEmployeeGatewayService;

    @Override
    @PostMapping()
    public ResponseEntity<GatewayResponseDTO> createEmployee(
            @RequestPart(value = "user") JsonNode request,
            @RequestPart(value = "photo", required = false) MultipartFile photoFile
    ) {

        return authorizationEmployeeGatewayService.createEmployee(request, photoFile);
    }

    @Override
    @PatchMapping("/{id}/delete")
    public ResponseEntity<Void> updateEmployeeDeletionStatus(
            @PathVariable("id") UUID id,
            @RequestBody JsonNode employeeDeletionRequestJson
    ) {

        return authorizationEmployeeGatewayService.updateEmployeeDeletionStatus(id, employeeDeletionRequestJson);
    }

    @Override
    @GetMapping()
    public ResponseEntity<GatewayResponseDTO> getFilteredEmployees(
            @RequestParam(name = "role", required = false) List<String> role,
            @RequestParam(name = "status", required = false) List<String> status,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestParam(name = "sort", required = false) String sort
    ) {

        return authorizationEmployeeGatewayService.getFilteredEmployees(role, status, page, size, sort);
    }

    @Override
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateEmployeeByAdmin(
            @PathVariable("id") UUID id,
            @RequestBody JsonNode employeeByAdminJson) {

        return authorizationEmployeeGatewayService.updateEmployeeByAdmin(id, employeeByAdminJson);
    }

    @Override
    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> changeAccountStatus(
            @PathVariable("id") UUID id,
            @RequestBody JsonNode changeEmployeeStatusRequestJson
    ) {

        return authorizationEmployeeGatewayService.changeAccountStatus(id, changeEmployeeStatusRequestJson);
    }

    @Override
    @PatchMapping("/{id}/role")
    public ResponseEntity<Void> changeDefaultRole(
            @PathVariable UUID id,
            @RequestBody JsonNode changeDefaultRoleRequestJson
    ) {

        return authorizationEmployeeGatewayService.changeDefaultRole(id, changeDefaultRoleRequestJson);
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<GatewayResponseDTO> getEmployeeById(@PathVariable("id") UUID id) {

        return authorizationEmployeeGatewayService.getEmployeeById(id);
    }

    @Override
    @GetMapping("/{id}/photo")
    public ResponseEntity<GatewayResponseDTO> getEmployeePhoto(
            @PathVariable("id") UUID id) {

        return authorizationEmployeeGatewayService.getEmployeePhoto(id);
    }

    @Override
    @PatchMapping("/{id}")
    public ResponseEntity<Void> changeEmployeePasswordByAdmin(
            @PathVariable("id") UUID id,
            @RequestBody JsonNode changeEmployeePasswordByAdminRequestJson) {

        return authorizationEmployeeGatewayService.changeEmployeePasswordByAdmin(id,
                changeEmployeePasswordByAdminRequestJson);
    }

    @Override
    @PutMapping(
            value = "{id}/photo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<GatewayResponseDTO> updateEmployeePhoto(
            @PathVariable UUID id,
            @ModelAttribute JsonNode photoEmployeeJson) {

        return authorizationEmployeeGatewayService.updateEmployeePhoto(id, photoEmployeeJson);
    }
}
