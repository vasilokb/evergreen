package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.controller.AccountController;
import aston.lab.authorizationserver.dto.response.AccountStatusesDto;
import aston.lab.authorizationserver.service.AccountStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/v1.0/account")
@RequiredArgsConstructor
public class AccountControllerImpl implements AccountController {

    private final AccountStatusService accountStatusService;

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/statuses")
    public ResponseEntity<AccountStatusesDto> getAllStatuses() {
        return ResponseEntity.ok(accountStatusService.getAllStatuses());
    }

}