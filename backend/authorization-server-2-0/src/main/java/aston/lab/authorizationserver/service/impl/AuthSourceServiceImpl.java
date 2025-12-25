package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AuthSource;
import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.data.repository.AuthSourceRepository;
import aston.lab.authorizationserver.exception.AccountNotFoundException;
import aston.lab.authorizationserver.notification.NotificationSender;
import aston.lab.authorizationserver.notification.message.direct.NewAuthDeviceIdMessage;
import aston.lab.authorizationserver.notification.message.direct.NewAuthIpMessage;
import aston.lab.authorizationserver.service.AuthSourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class AuthSourceServiceImpl implements AuthSourceService {

    private final AuthSourceRepository authSourceRepository;
    private final NotificationSender notificationSender;
    private final AccountRepository accountRepository;

    public AuthSource findOrCreateAuthSource(String ipAddress, UUID deviceId, String userAgent, UUID jti,
                                             UUID accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Аккаунт с таким ID не найден"));
        return authSourceRepository
                .findByIpAddressAndDeviceIdAndAccountId(ipAddress, deviceId, accountId)
                .map(authSource -> {
                    authSource.setJti(jti);
                    authSource.setLastAuthTime(LocalDateTime.now());
                    return authSourceRepository.save(authSource);
                })
                .orElseGet(() -> {
                    if (isNewDevice(deviceId)) {
                        notificationSender.send(new NewAuthDeviceIdMessage(deviceId));
                    } else if (isNewIp(ipAddress)) {
                        notificationSender.send(new NewAuthIpMessage(deviceId, ipAddress));
                    }

                    return authSourceRepository.save(createAuthSource(ipAddress, deviceId, userAgent, jti, account));
                });
    }

    public List<AuthSource> findByEmployeeId(UUID employeeId) {
        return authSourceRepository.findByAccount_EmployeeId(employeeId);
    }

    private boolean isNewDevice(UUID deviceId) {
        return !authSourceRepository.existsByDeviceId(deviceId);
    }

    private boolean isNewIp(String ipAddress) {
        return !authSourceRepository.existsByIpAddress(ipAddress);
    }

    private AuthSource createAuthSource(String ipAddress, UUID deviceId, String userAgent, UUID jti, Account account) {
        return AuthSource.builder()
                .deviceId(deviceId)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .jti(jti)
                .account(account)
                .lastAuthTime(LocalDateTime.now())
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .build();
    }

}

