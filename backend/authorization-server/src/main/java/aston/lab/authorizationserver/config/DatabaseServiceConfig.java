package aston.lab.authorizationserver.config;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.generator.HashPasswordGenerator;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DatabaseServiceConfig {

    private final AccountRepository accountRepository;
    private final HashPasswordGenerator hashPasswordGenerator;
    private final TransactionTemplate transactionTemplate;

    @Bean
    @ConditionalOnProperty(name = "db-service-operation.initialization.enabled", havingValue = "true")
    public ApplicationListener<ApplicationReadyEvent> databaseInitializer() {
        return event -> transactionTemplate.executeWithoutResult(status -> {
//            initializeDatabase();
        });
    }

    @Transactional
    protected void initializeDatabase() {
        // TODO для генерации соли, хэширования паролей для существующих записей в БД
        System.out.println("\nUpdating db (hashing passwords).");
        List<Account> accounts = accountRepository.findAll();

        accounts.forEach(account -> {
            account.getOldPasswords().size();
        });

        accounts.forEach(account -> {
            String password = account.getPassword();
            String hashPassword = hashPasswordGenerator.generatePasswordHashSalt(password);
            account.setPassword(hashPassword);
        });
        accountRepository.saveAll(accounts);
        System.out.println("Update is done.\n");
    }

}