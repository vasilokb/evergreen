package aston.lab.authorizationserver.dto.response;

import aston.lab.authorizationserver.data.constant.AccountStatus;

import java.util.List;
import java.util.UUID;

public record AccountResponseDto(UUID accountId, String email, Long roleId, List<Long> additionalRoles,
                                 AccountStatus status) {
}
