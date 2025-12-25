package aston.lab.authorizationserver.dto.response;

import java.util.UUID;

public record ChangeEmployeePasswordByAdminResponseDto(UUID employeeId, String message) {
}
