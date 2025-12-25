package aston.lab.authorizationserver.data.repository;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.data.model.AccountRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRoleRepository extends JpaRepository<AccountRole, AccountRoleId> {

    Optional<AccountRole> findByAccountAndIsDefault(Account account, boolean isDefault);

    @Query(value = """
            SELECT role_id
            FROM account_role
            WHERE account_id = :accountId
            """, nativeQuery = true)
    Long findRoleIdByAccountId(UUID accountId);

    @Query(value = """
            SELECT role_id
            FROM account_role
            WHERE account_id = :accountId
            """, nativeQuery = true)
    List<Long> findAllRoleIdByAccountId (UUID accountId);

    @Query("""
            SELECT CASE WHEN COUNT(ar) > 0 THEN TRUE ELSE FALSE END
            FROM AccountRole ar
            WHERE ar.account.id = :accountId
            AND ar.role.roleId = :roleId
            """)
    boolean existsByAccountIdAndRoleId(@Param("accountId") UUID accountId, @Param("roleId") Long roleId);

    List<AccountRole> findAllByAccountId(UUID accountId);
}
