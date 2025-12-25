package aston.lab.authorizationserver.data.repository;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AuthSource;
import aston.lab.authorizationserver.data.model.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, UUID> {

    Optional<LoginAttempt> findByAccount(Account account);

    @Query(value = """
            SELECT COUNT(l) FROM LoginAttempt l
            WHERE l.account = :account
            AND l.authSource = :authSource
            AND l.is_successful = false
            AND l.createdAt > :cutoff
            """)
    long countFailedAttemptsSince(@Param("account") Account account,
                                  @Param("authSource") AuthSource authSource,
                                  @Param("cutoff") LocalDateTime cutoff);

}
