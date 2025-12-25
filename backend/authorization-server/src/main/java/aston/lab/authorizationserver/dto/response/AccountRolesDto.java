package aston.lab.authorizationserver.dto.response;

import java.util.UUID;

public record AccountRolesDto(UUID accountId, String[] roles) {
}
