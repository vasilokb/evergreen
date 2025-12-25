package aston.lab.authorizationserver.dto.request;

import aston.lab.authorizationserver.data.constant.AccountStatus;

public record AccountChangeStatusRequestDto(AccountStatus status) {
}
