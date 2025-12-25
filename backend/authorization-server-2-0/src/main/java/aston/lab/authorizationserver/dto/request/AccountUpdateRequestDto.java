package aston.lab.authorizationserver.dto.request;

import java.util.List;
import java.util.UUID;

public record AccountUpdateRequestDto(UUID employeeId, String email, Long roleId, List<Long> additionalRoles) {
}
