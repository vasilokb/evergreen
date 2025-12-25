package aston.lab.authorizationserver.factory;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AuthSource;
import aston.lab.authorizationserver.data.model.LoginAttempt;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class LoginAttemptFactory {

    public LoginAttempt successAttempt(final Account account, final AuthSource authSource) {
        return builderLoginAttempt(account, authSource).is_successful(true).build();
    }

    public LoginAttempt failAttempt(final Account account, final AuthSource authSource) {
        return builderLoginAttempt(account, authSource).is_successful(false).build();
    }

    private LoginAttempt.LoginAttemptBuilder builderLoginAttempt(Account account, AuthSource authSource) {
        return LoginAttempt.builder()
                .account(account)
                .authSource(authSource)
                .createdAt(LocalDateTime.now());
    }

}

