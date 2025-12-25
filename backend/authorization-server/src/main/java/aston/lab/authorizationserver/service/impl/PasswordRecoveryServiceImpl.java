package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.dto.request.ResetPasswordRequestDto;
import aston.lab.authorizationserver.dto.request.SetNewPasswordRequestDto;
import aston.lab.authorizationserver.dto.request.ValidateCodeRequestDto;
import aston.lab.authorizationserver.dto.response.SetNewPasswordResponseDto;
import aston.lab.authorizationserver.dto.response.SuccessResponseDTO;
import aston.lab.authorizationserver.exception.ResetCodeIncorrectException;
import aston.lab.authorizationserver.factory.NotificationMessageFactory;
import aston.lab.authorizationserver.generator.HashPasswordGenerator;
import aston.lab.authorizationserver.notification.NotificationSender;
import aston.lab.authorizationserver.service.PasswordRecoveryService;
import aston.lab.authorizationserver.generator.ResetCodeGenerator;
import aston.lab.authorizationserver.service.ResetCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class PasswordRecoveryServiceImpl implements PasswordRecoveryService {

    private final ResetCodeService resetCodeService;
    private final AccountRepository accountRepository;
    private final ResetCodeGenerator resetCodeGenerator;
    private final NotificationSender notificationSender;
    private final NotificationMessageFactory notificationMessageFactory;
    private final HashPasswordGenerator hashPasswordGenerator;

    public void resetPassword(ResetPasswordRequestDto resetPasswordRequestDto) {
        String email = resetPasswordRequestDto.getEmail();

        if (!accountRepository.existsByLogin(email)) {
            throw new IllegalArgumentException("Аккаунт с таким email не найден");
        }

        String code = resetCodeGenerator.generate();

        resetCodeService.saveResetCode(email, code);

        notificationSender.send(notificationMessageFactory.createPasswordResetMessage(email, code));
    }

    public void validateCode(ValidateCodeRequestDto validateCodeRequestDto) {
        if (isInvalidResetCode(validateCodeRequestDto.getEmail(), validateCodeRequestDto.getResetCode())) {
            throw new ResetCodeIncorrectException();
        }
    }

    @Transactional
    public SetNewPasswordResponseDto setNewPassword(SetNewPasswordRequestDto setNewPasswordRequestDto) {
        String email = setNewPasswordRequestDto.getEmail();
        String code = setNewPasswordRequestDto.getResetCode();

        if (isInvalidResetCode(email, code)) {
            throw new ResetCodeIncorrectException();
        }

        String password = setNewPasswordRequestDto.getNewPassword();
        String hashPassword = hashPasswordGenerator.generatePasswordHashSalt(password);

        accountRepository
                .findByLogin(email)
                .ifPresent(account -> accountRepository.updatePassword(account.getId(), hashPassword));

        resetCodeService.deleteResetCode(email, code);
        return new SetNewPasswordResponseDto(email, "Процедура восстановления успешно завершена");
    }

    private boolean isInvalidResetCode(String email, String code) {
        return !resetCodeService.existResetCode(email, code);
    }

}
