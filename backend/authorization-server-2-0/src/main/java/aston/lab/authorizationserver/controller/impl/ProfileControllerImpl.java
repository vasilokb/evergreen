package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.controller.ProfileController;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordRequestDto;
import aston.lab.authorizationserver.dto.response.ChangeEmployeePasswordResponseDto;
import aston.lab.authorizationserver.facade.AuthenticationFacade;
import aston.lab.authorizationserver.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1.0/profile")
@RequiredArgsConstructor
@Slf4j
public class ProfileControllerImpl implements ProfileController {

    private final AccountService accountService;

    @PatchMapping("/password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ChangeEmployeePasswordResponseDto> changePassword(
            AuthenticationFacade authentication,
            @Valid @RequestBody ChangeEmployeePasswordRequestDto changeEmployeePasswordRequestDto
    ) {
        accountService.changeEmployeePassword(authentication.getEmployeeId(), changeEmployeePasswordRequestDto);

        return ResponseEntity.ok(new ChangeEmployeePasswordResponseDto("Пароль успешно изменен"));
    }

}