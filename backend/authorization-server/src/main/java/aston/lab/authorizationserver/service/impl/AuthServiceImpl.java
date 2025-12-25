package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.config.AuthProperties;
import aston.lab.authorizationserver.constant.CustomHttpHeaders;
import aston.lab.authorizationserver.data.constant.AccountStatus;
import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AuthSource;
import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.data.repository.LoginAttemptRepository;
import aston.lab.authorizationserver.dto.request.LoginRequestDto;
import aston.lab.authorizationserver.dto.response.AuthResponseWithTokens;
import aston.lab.authorizationserver.dto.response.LogoutResponseDto;
import aston.lab.authorizationserver.exception.AccountBlockedException;
import aston.lab.authorizationserver.exception.TooManyAttemptsException;
import aston.lab.authorizationserver.factory.AuthResponseFactory;
import aston.lab.authorizationserver.factory.LoginAttemptFactory;
import aston.lab.authorizationserver.generator.HashPasswordGenerator;
import aston.lab.authorizationserver.service.AuthService;
import aston.lab.authorizationserver.service.AuthSourceService;
import aston.lab.authorizationserver.service.RevokedTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthProperties authProperties;
    private final AuthResponseFactory authResponseFactory;
    private final AccountRepository accountRepository;
    private final LoginAttemptRepository loginAttemptRepository;
    private final LoginAttemptFactory loginAttemptFactory;
    private final AuthSourceService authSourceService;
    private final RevokedTokenService revokedTokenService;
    private final HashPasswordGenerator hashPasswordGenerator;

    @Override
    public AuthResponseWithTokens login(LoginRequestDto loginRequestDto, Map<String, String> headers) {

        String login = loginRequestDto.getLogin();

        Account account = accountRepository
                .findByLogin(login)
                .orElseThrow(() -> new IllegalArgumentException("Неверный логин или пароль"));

        if (isAccountBlocked(account)) {
            throw new AccountBlockedException();
        }

        String ipAddress = headers.get(CustomHttpHeaders.X_ACCOUNT_IP);
        String deviceId = headers.get(CustomHttpHeaders.X_DEVICE_ID);
        String userAgent = headers.get(HttpHeaders.USER_AGENT);

        UUID jti = UUID.randomUUID();
        UUID employeeId = account.getEmployee().getId();
        AuthSource authSource = authSourceService.findOrCreateAuthSource(ipAddress, UUID.fromString(deviceId),
                userAgent, jti, employeeId);

        if (isAccountTemporarilyLockedForAuthSource(account, authSource)) {
            throw new TooManyAttemptsException();
        }

        String passwordFromDto = loginRequestDto.getPassword();
        String hashPassword = account.getPassword();

        if (!hashPasswordGenerator.verifyPassword(passwordFromDto, hashPassword)) {
            recordFailedAttempt(account, authSource);
            throw new IllegalArgumentException("Неверный логин или пароль");
        }

        recordSuccessfulAttempt(account, authSource);

        return authResponseFactory.generateAuthResponse(account, jti);
    }

    @Override
    public LogoutResponseDto logout(UUID jti) {
        revokedTokenService.revokeToken(jti);
        return new LogoutResponseDto(Instant.now().toString());
    }

    private boolean isAccountBlocked(Account account) {
        return account.getStatus() == AccountStatus.BLOCKED;
    }

    private boolean isAccountTemporarilyLockedForAuthSource(Account account, AuthSource authSource) {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(authProperties.getFailedAttemptsLifetime());
        return loginAttemptRepository.countFailedAttemptsSince(account, authSource, cutoff) >= authProperties.getMaxFailedAttempts();
    }

    @Deprecated
    private boolean isInvalidPassword(Account account, String password) {
        return !account.getPassword().equals(password); // TODO: сделать это правильно и безопасно
    }

    private void recordFailedAttempt(Account account, AuthSource authSource) {
        loginAttemptRepository.save(loginAttemptFactory.failAttempt(account, authSource));
    }

    private void recordSuccessfulAttempt(Account account, AuthSource authSource) {
        loginAttemptRepository.save(loginAttemptFactory.successAttempt(account, authSource));
    }

}