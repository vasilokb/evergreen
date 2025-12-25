package aston.lab.authorizationserver.factory;

import aston.lab.authorizationserver.data.constant.AccountStatus;
import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AuthSource;
import aston.lab.authorizationserver.data.model.LoginAttempt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ExtendWith(MockitoExtension.class)
class LoginAttemptFactoryTest {

    private LoginAttemptFactory loginAttemptFactory;

    private Account account;
    private AuthSource authSource;

    @BeforeEach
    void setUp() {
        loginAttemptFactory = new LoginAttemptFactory();

        account = Account.builder()
                .id(UUID.randomUUID())
                .login("testuser")
                .password("password")
                .status(AccountStatus.ACTIVE)
                .employeeId(UUID.randomUUID())
                .build();

        authSource = AuthSource.builder()
                .id(UUID.randomUUID())
                .deviceId(UUID.randomUUID())
                .ipAddress("192.168.1.1")
                .userAgent("Mozilla/5.0")
                .account(account)
                .build();
    }

    @Test
    @DisplayName("Должен создавать попытки входа с разными аккаунтами")
    void successAttempt_WithDifferentAccounts_ShouldCreateDistinctAttempts() {

        Account anotherAccount = Account.builder()
                .id(UUID.randomUUID())
                .login("anotheruser")
                .password("password")
                .status(AccountStatus.ACTIVE)
                .employeeId(UUID.randomUUID())
                .build();

        LoginAttempt attempt1 = loginAttemptFactory.successAttempt(account, authSource);
        LoginAttempt attempt2 = loginAttemptFactory.successAttempt(anotherAccount, authSource);

        assertThat(attempt1.getAccount()).isEqualTo(account);
        assertThat(attempt2.getAccount()).isEqualTo(anotherAccount);
        assertThat(attempt1.getAccount()).isNotEqualTo(attempt2.getAccount());
    }

    @Test
    @DisplayName("Должен создавать попытки входа с разными источниками аутентификации")
    void successAttempt_WithDifferentAuthSources_ShouldCreateDistinctAttempts() {

        AuthSource anotherAuthSource = AuthSource.builder()
                .id(UUID.randomUUID())
                .deviceId(UUID.randomUUID())
                .ipAddress("10.0.0.1")
                .userAgent("Chrome/91.0")
                .account(account)
                .build();

        LoginAttempt attempt1 = loginAttemptFactory.successAttempt(account, authSource);
        LoginAttempt attempt2 = loginAttemptFactory.successAttempt(account, anotherAuthSource);

        assertThat(attempt1.getAuthSource()).isEqualTo(authSource);
        assertThat(attempt2.getAuthSource()).isEqualTo(anotherAuthSource);
        assertThat(attempt1.getAuthSource()).isNotEqualTo(attempt2.getAuthSource());
    }

    @Test
    @DisplayName("Должен корректно обрабатывать null аккаунт")
    void successAttempt_WithNullAccount_ShouldCreateAttemptWithNullAccount() {

        LoginAttempt loginAttempt = loginAttemptFactory.successAttempt(null, authSource);

        assertThat(loginAttempt).isNotNull();
        assertThat(loginAttempt.is_successful()).isTrue();
        assertThat(loginAttempt.getAccount()).isNull();
        assertThat(loginAttempt.getAuthSource()).isEqualTo(authSource);
    }

    @Test
    @DisplayName("Должен корректно обрабатывать null источник аутентификации")
    void successAttempt_WithNullAuthSource_ShouldCreateAttemptWithNullAuthSource() {

        LoginAttempt loginAttempt = loginAttemptFactory.successAttempt(account, null);

        assertThat(loginAttempt).isNotNull();
        assertThat(loginAttempt.is_successful()).isTrue();
        assertThat(loginAttempt.getAccount()).isEqualTo(account);
        assertThat(loginAttempt.getAuthSource()).isNull();
    }

    @Test
    @DisplayName("Должен корректно обрабатывать оба null параметра")
    void successAttempt_WithBothNullParameters_ShouldCreateAttempt() {

        LoginAttempt loginAttempt = loginAttemptFactory.successAttempt(null, null);

        assertThat(loginAttempt).isNotNull();
        assertThat(loginAttempt.is_successful()).isTrue();
        assertThat(loginAttempt.getAccount()).isNull();
        assertThat(loginAttempt.getAuthSource()).isNull();
    }

    @Test
    @DisplayName("Попытки входа должны иметь правильные значения флага успешности")
    void attempts_ShouldHaveCorrectSuccessFlags() {

        LoginAttempt successAttempt = loginAttemptFactory.successAttempt(account, authSource);
        LoginAttempt failAttempt = loginAttemptFactory.failAttempt(account, authSource);

        assertThat(successAttempt.is_successful())
                .as("Success attempt should have is_successful = true")
                .isTrue();

        assertThat(failAttempt.is_successful())
                .as("Fail attempt should have is_successful = false")
                .isFalse();
    }

    @Test
    @DisplayName("Должен создавать валидные объекты LoginAttempt для Builder паттерна")
    void builderLoginAttempt_ShouldCreateValidBuilder() {

        LoginAttempt successAttempt = loginAttemptFactory.successAttempt(account, authSource);
        LoginAttempt failAttempt = loginAttemptFactory.failAttempt(account, authSource);

        assertThat(successAttempt).isNotNull();
        assertThat(failAttempt).isNotNull();

        assertThat(successAttempt.toString()).isNotBlank();
        assertThat(failAttempt.toString()).isNotBlank();

        assertThat(successAttempt.hashCode()).isNotEqualTo(failAttempt.hashCode());
    }

}
