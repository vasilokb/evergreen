package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.OldPassword;
import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordByAdminRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordRequestDto;
import aston.lab.authorizationserver.dto.response.ChangeEmployeePasswordByAdminResponseDto;
import aston.lab.authorizationserver.exception.PasswordUsedEarlierException;
import aston.lab.authorizationserver.factory.NotificationMessageFactory;
import aston.lab.authorizationserver.generator.HashPasswordGenerator;
import aston.lab.authorizationserver.notification.NotificationSender;
import aston.lab.authorizationserver.service.PasswordChangeService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PasswordChangeServiceImpl implements PasswordChangeService {

    private static final int OLD_PASSWORDS_CHECK_COUNT = 5;

    private final AccountRepository accountRepository;
    private final HashPasswordGenerator hashPasswordGenerator;
    private final NotificationSender notificationSender;
    private final NotificationMessageFactory notificationMessageFactory;
    private final RevokedTokenServiceImpl revokedTokenService;

    public PasswordChangeServiceImpl(AccountRepository accountRepository,
                                     HashPasswordGenerator hashPasswordGenerator,
                                     NotificationSender notificationSender,
                                     NotificationMessageFactory notificationMessageFactory,
                                     RevokedTokenServiceImpl revokedTokenService) {
        this.accountRepository = accountRepository;
        this.hashPasswordGenerator = hashPasswordGenerator;
        this.notificationSender = notificationSender;
        this.notificationMessageFactory = notificationMessageFactory;
        this.revokedTokenService = revokedTokenService;
    }

    @Override
    @Transactional
    public void changeEmployeePassword(UUID employeeId,
                                       ChangeEmployeePasswordRequestDto changeEmployeePasswordRequestDto) {
        Account account = accountRepository
                .findByEmployeeId(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Аккаунт с таким employee_id не найден"));

        String newPassword = changeEmployeePasswordRequestDto.newPassword();

        checkOldPassword(account, newPassword);
        String hashPassword = hashPasswordGenerator.generatePasswordHashSalt(newPassword);
        account.setPassword(hashPassword);

        accountRepository.save(account);

        revokedTokenService.revokeToken(employeeId);

        notificationSender.send(
                notificationMessageFactory.createPasswordUpdateMessage(account.getLogin(), employeeId)
        );
    }

    private void checkOldPassword(Account account, String newPassword) {
        account.getOldPasswords().stream()
                .map(OldPassword::getPassword)
                .limit(OLD_PASSWORDS_CHECK_COUNT)
                .filter(oldPassword -> hashPasswordGenerator.verifyPassword(newPassword, oldPassword))
                .findAny()
                .ifPresent(p -> {
                    throw new PasswordUsedEarlierException();
                });
    }

    @Override
    @Transactional
    public ChangeEmployeePasswordByAdminResponseDto changeEmployeePasswordByAdmin(
            UUID employeeId,
            ChangeEmployeePasswordByAdminRequestDto changeEmployeePasswordByAdminRequestDto) {
        Account account = accountRepository
                .findByEmployeeId(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Сотрудник с таким ID не найден"));
        if (account.getPassword().equals(changeEmployeePasswordByAdminRequestDto.newPassword())) {
            throw new IllegalArgumentException("Новый пароль не соответствует требованиям, " +
                    "Старый и новый пароли совпадают");
        }
        String rawPassword = changeEmployeePasswordByAdminRequestDto.newPassword();
        checkOldPassword(account, rawPassword);
        String hashPassword = hashPasswordGenerator.generatePasswordHashSalt(rawPassword);
        account.setPassword(hashPassword);
        accountRepository.save(account);

        revokedTokenService.revokeToken(employeeId);
        notificationSender.send(notificationMessageFactory.createPasswordUpdateByAdminMessage(account.getLogin(),
                "Ваш пароль был изменен администратором"));

        return new ChangeEmployeePasswordByAdminResponseDto(employeeId, "Пароль успешно изменен");
    }

}
