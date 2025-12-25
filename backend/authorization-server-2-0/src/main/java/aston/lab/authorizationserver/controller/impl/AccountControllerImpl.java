package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.controller.AccountController;
import aston.lab.authorizationserver.dto.request.AccountCreateRequestDto;
import aston.lab.authorizationserver.dto.request.AccountUpdateRequestDto;
import aston.lab.authorizationserver.dto.response.AccountCreateResponseDto;
import aston.lab.authorizationserver.dto.response.AccountResponseDto;
import aston.lab.authorizationserver.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1.0/account")
@RequiredArgsConstructor
@Slf4j
public class AccountControllerImpl implements AccountController {

    private final AccountService accountService;

    @PostMapping()
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<AccountCreateResponseDto> createAccount(@RequestBody @Valid AccountCreateRequestDto accountCreateRequestDto) {
        return ResponseEntity.ok(accountService.createAccount(accountCreateRequestDto));
    }

    @Override
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AccountResponseDto>> getAccountById(List<UUID> employeeIds) {
        return ResponseEntity.ok(accountService.getAccountByEmployeeIds(employeeIds));
    }


    @Override
    @PutMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<AccountResponseDto> updateAccount(AccountUpdateRequestDto accountUpdateRequestDto) {
        return ResponseEntity.ok(accountService.updateAccount(accountUpdateRequestDto));
    }

}