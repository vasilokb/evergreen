package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.controller.EmployeeController;
import aston.lab.authorizationserver.dto.request.AccountChangeStatusRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordByAdminRequestDto;
import aston.lab.authorizationserver.dto.response.ChangeEmployeePasswordByAdminResponseDto;
import aston.lab.authorizationserver.dto.response.SuccessResponseDto;
import aston.lab.authorizationserver.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1.0/employees")
@RequiredArgsConstructor
public class EmployeeControllerImpl implements EmployeeController {

    private final AccountService accountService;

    @Override
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ChangeEmployeePasswordByAdminResponseDto> changeEmployeePasswordByAdmin(
            @PathVariable("id") UUID id,
            @Valid @RequestBody ChangeEmployeePasswordByAdminRequestDto changeEmployeePasswordByAdminRequestDto) {

        return ResponseEntity.ok(accountService.changeEmployeePasswordByAdmin(id,
                changeEmployeePasswordByAdminRequestDto));
    }

    @Override
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<SuccessResponseDto> changeAccountStatusByAdmin(
            @PathVariable UUID id,
            @RequestBody AccountChangeStatusRequestDto changeStatusRequestDto) {
        accountService.changeStatus(id, changeStatusRequestDto);
        return ResponseEntity.ok(new SuccessResponseDto("Статус обновлен"));
    }

}
