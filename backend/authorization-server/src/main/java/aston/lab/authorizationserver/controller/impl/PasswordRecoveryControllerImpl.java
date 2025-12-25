package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.controller.PasswordRecoveryController;
import aston.lab.authorizationserver.dto.request.ResetPasswordRequestDto;
import aston.lab.authorizationserver.dto.request.SetNewPasswordRequestDto;
import aston.lab.authorizationserver.dto.request.ValidateCodeRequestDto;
import aston.lab.authorizationserver.dto.response.SetNewPasswordResponseDto;
import aston.lab.authorizationserver.dto.response.SuccessResponseDTO;
import aston.lab.authorizationserver.service.PasswordRecoveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/v1.0/recovery")
public class PasswordRecoveryControllerImpl implements PasswordRecoveryController {

    private final PasswordRecoveryService passwordRecoveryService;

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequestDto resetPasswordRequestDto) {
        passwordRecoveryService.resetPassword(resetPasswordRequestDto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/validate-code")
    public ResponseEntity<Void> validateCode(@Valid @RequestBody ValidateCodeRequestDto validateCodeRequestDto) {
        passwordRecoveryService.validateCode(validateCodeRequestDto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/set-new-password")
    public ResponseEntity<SetNewPasswordResponseDto> setNewPassword(@Valid @RequestBody SetNewPasswordRequestDto setNewPasswordRequestDto) {
        SetNewPasswordResponseDto response = passwordRecoveryService.setNewPassword(setNewPasswordRequestDto);
        return ResponseEntity.ok(response);
    }

}
