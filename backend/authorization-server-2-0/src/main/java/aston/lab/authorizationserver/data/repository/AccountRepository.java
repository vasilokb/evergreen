package aston.lab.authorizationserver.data.repository;

import aston.lab.authorizationserver.data.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    Optional<Account> findByLogin(String login);

    boolean existsByLogin(String login);

    boolean existsByEmployeeId(UUID employeeId);

    Optional<Account> findByEmployeeId(UUID employeeId);

    @Modifying
    @Query("""
            UPDATE Account a
            SET a.password = :password
            WHERE a.id = :id
            """)
    void updatePassword(@Param("id") UUID id, @Param("password") String password);

    @Query(value = """
            select a
            from Account a
            where a.employeeId in :employeeIds
            """)
    List<Account> getAccountsByIds(List<UUID> employeeIds);

}
