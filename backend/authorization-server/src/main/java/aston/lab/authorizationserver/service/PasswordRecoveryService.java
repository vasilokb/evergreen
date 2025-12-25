package aston.lab.authorizationserver.service;

import aston.lab.authorizationserver.dto.request.ResetPasswordRequestDto;
import aston.lab.authorizationserver.dto.request.SetNewPasswordRequestDto;
import aston.lab.authorizationserver.dto.request.ValidateCodeRequestDto;
import aston.lab.authorizationserver.dto.response.SetNewPasswordResponseDto;

public interface PasswordRecoveryService {

    void resetPassword(ResetPasswordRequestDto resetPasswordRequestDto);

    void validateCode(ValidateCodeRequestDto ValidateCodeRequestDto);

    SetNewPasswordResponseDto setNewPassword(SetNewPasswordRequestDto setNewPasswordRequestDto);

}
