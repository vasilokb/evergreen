package aston.lab.gatewayserver.config.feign.authorization;

import aston.lab.gatewayserver.config.feign.FeignConfig;
import aston.lab.gatewayserver.constant.CustomHttpHeaders;
import aston.lab.gatewayserver.dto.request.authorization.LoginRequestDto;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.UUID;

@FeignClient(
        name = "authorization-service",
        url = "${gateway.services.authorization-service.base-url}",
        configuration = FeignConfig.class
)
public interface AuthorizationClient {

    @PostMapping("/api/auth/v1.0/login")
    ResponseEntity<JsonNode> login(
            @RequestHeader(CustomHttpHeaders.X_ACCOUNT_IP) String accountIp,
            @RequestHeader(CustomHttpHeaders.X_DEVICE_ID) String deviceId,
            @RequestHeader(HttpHeaders.USER_AGENT) String userAgent,
            @RequestBody LoginRequestDto loginRequestDto
    );

    @PostMapping("/api/auth/v1.0/logout")
    ResponseEntity<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationToken);

    @GetMapping("/api/auth/v1.0/account/statuses")
    ResponseEntity<JsonNode> getAllStatuses(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationToken);

    @PostMapping()
    ResponseEntity<JsonNode> createEmployee(
            @RequestPart(value = "user") JsonNode request,
            @RequestPart(value = "photo", required = false) MultipartFile photoFile);

    @PatchMapping("/api/auth/v1.0/employees/{id}/delete")
    ResponseEntity<Void> updateEmployeeDeletionStatus(
            @PathVariable("id") UUID id,
            @RequestBody JsonNode employeeDeletionRequestDto);

    @GetMapping()
    ResponseEntity<JsonNode> getFilteredEmployees(
            @RequestParam(name = "role", required = false) List<String> role,
            @RequestParam(name = "status", required = false) List<String> status,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestParam(name = "sort", required = false) String sort);

    @PutMapping("/api/auth/v1.0/employees/{id}")
    ResponseEntity<Void> updateEmployeeByAdmin(
            @PathVariable("id") UUID id,
            @RequestBody JsonNode dto);

    @PatchMapping("/api/auth/v1.0/employees/{id}/status")
    ResponseEntity<Void> changeAccountStatus(
            @PathVariable("id") UUID id,
            @RequestBody JsonNode changeEmployeeStatusRequestDto);

    @PatchMapping("/api/auth/v1.0/employees/{id}/role")
    ResponseEntity<Void> changeDefaultRole(
            @PathVariable UUID id,
            @RequestBody JsonNode changeDefaultRoleRequestDto);

    @GetMapping("/api/auth/v1.0/employees/{id}")
    ResponseEntity<JsonNode> getEmployeeById(@PathVariable("id") UUID id);

    @GetMapping("/api/auth/v1.0/employees/{id}/photo")
    ResponseEntity<JsonNode> getEmployeePhoto(
            @PathVariable("id") UUID id);

    @PatchMapping("/api/auth/v1.0/employees/{id}")
    ResponseEntity<Void> changeEmployeePasswordByAdmin(
            @PathVariable("id") UUID id,
            @RequestBody JsonNode changeEmployeePasswordByAdminRequestDto);


    @PutMapping(
            value = "/api/auth/v1.0/employees/{id}/photo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    ResponseEntity<JsonNode> updateEmployeePhoto(
            @PathVariable UUID id,
            @ModelAttribute JsonNode dto);

    @PostMapping("/api/auth/v1.0/recovery/reset-password")
    ResponseEntity<Void> resetPassword(@RequestBody JsonNode resetPasswordRequestDto);

    @PostMapping("/api/auth/v1.0/recovery/validate-code")
    ResponseEntity<Void> validateCode(@RequestBody JsonNode validateCodeRequestDto);

    @PostMapping("/api/auth/v1.0/recovery/set-new-password")
    ResponseEntity<Void> setNewPassword(@RequestBody JsonNode setNewPasswordRequestDto);

    @GetMapping("/api/auth/v1.0/employees/position")
    ResponseEntity<JsonNode> getAllPositions();

    @GetMapping("/api/auth/v1.0/profile/{id}")
    ResponseEntity<JsonNode> getEmployeeProfile(
            @PathVariable("id") UUID id);
    @PatchMapping("/api/auth/v1.0/profile/password")
    ResponseEntity<Void> changePassword(
            //AuthenticationFacade authentication,
            @RequestBody JsonNode changeEmployeePasswordRequestDto);

    @PatchMapping("/api/auth/v1.0/profile/{id}/update")
    ResponseEntity<Void> sendRequestForUpdate(
            @PathVariable("id") UUID id,
            @RequestBody JsonNode updateEmployeeDataDto);

    @GetMapping("/api/auth/v1.0/role")
    ResponseEntity<JsonNode> getAllRoles();

    @PostMapping("/api/auth/v1.0/token/validate")
    ResponseEntity<JsonNode> validateToken(@RequestBody JsonNode validateTokenRequestDto);

    @PostMapping("/api/auth/v1.0/token/refresh")
    ResponseEntity<JsonNode> refreshToken(@RequestBody JsonNode refreshTokenDto);

}
