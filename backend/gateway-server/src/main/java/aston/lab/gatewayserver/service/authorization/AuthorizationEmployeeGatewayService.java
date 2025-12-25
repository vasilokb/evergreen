package aston.lab.gatewayserver.service.authorization;

import aston.lab.gatewayserver.config.feign.authorization.AuthorizationClient;
import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.util.JsonDtoMapper;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorizationEmployeeGatewayService {

    private final AuthorizationClient authorizationClient;

    public ResponseEntity<GatewayResponseDTO> createEmployee(JsonNode request, MultipartFile photoFile) {

        return ResponseEntity.ok(JsonDtoMapper
                .toGatewayResponseDTO(authorizationClient
                        .createEmployee(request, photoFile).getBody()));
    }

    public ResponseEntity<Void> updateEmployeeDeletionStatus(UUID id, JsonNode employeeDeletionRequestJson) {
        authorizationClient.updateEmployeeDeletionStatus(id, employeeDeletionRequestJson);

        return ResponseEntity.ok().build();
    }

    public ResponseEntity<GatewayResponseDTO> getFilteredEmployees(List<String> role, List<String> status, int page,
                                                                   int size, String sort) {

        return ResponseEntity.ok(JsonDtoMapper
                .toGatewayResponseDTO(authorizationClient
                        .getFilteredEmployees(role, status, page, size, sort).getBody()));
    }

    public ResponseEntity<Void> updateEmployeeByAdmin(UUID id, JsonNode employeeByAdminJson) {
        authorizationClient.updateEmployeeByAdmin(id, employeeByAdminJson);

        return ResponseEntity.ok().build();
    }
    public ResponseEntity<Void> changeAccountStatus(UUID id, JsonNode changeEmployeeStatusRequestJson) {
        authorizationClient.changeAccountStatus(id, changeEmployeeStatusRequestJson);

        return ResponseEntity.ok().build();
    }

    public ResponseEntity<Void> changeDefaultRole(UUID id, JsonNode changeDefaultRoleRequestDto) {
        authorizationClient.changeDefaultRole(id, changeDefaultRoleRequestDto);

        return ResponseEntity.ok().build();
    }

    public ResponseEntity<GatewayResponseDTO> getEmployeeById(UUID id) {

        return ResponseEntity.ok(JsonDtoMapper
                .toGatewayResponseDTO(authorizationClient
                        .getEmployeeById(id).getBody()));
    }

    public ResponseEntity<GatewayResponseDTO> getEmployeePhoto(UUID id) {

        return ResponseEntity.ok(JsonDtoMapper
                .toGatewayResponseDTO(authorizationClient
                        .getEmployeePhoto(id).getBody()));
    }

    public ResponseEntity<Void> changeEmployeePasswordByAdmin(UUID id,
                                                              JsonNode changeEmployeePasswordByAdminRequestDto) {

        return ResponseEntity.ok().build();
    }

    public ResponseEntity<GatewayResponseDTO> updateEmployeePhoto(UUID id, JsonNode photoEmployeeJson) {

        return ResponseEntity.ok(JsonDtoMapper
                .toGatewayResponseDTO(authorizationClient
                        .updateEmployeePhoto(id, photoEmployeeJson).getBody()));
    }

}
