package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.dto.response.AccountStatusesDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "AccountController")
public interface AccountController {

    @Operation(
            summary = "EP 2.2.11.1 Получение всех статусов аккаунтов",
            description = "Этот метод позволяет получить все доступные статусы аккаунтов"
    )
    ResponseEntity<AccountStatusesDto> getAllStatuses();

}