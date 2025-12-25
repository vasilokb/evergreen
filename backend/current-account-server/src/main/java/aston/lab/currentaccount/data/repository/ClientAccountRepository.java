package aston.lab.currentaccount.data.repository;

import aston.lab.currentaccount.data.model.ClientAccount;
import aston.lab.currentaccount.util.EntityUtils.ClientAccountFields;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClientAccountRepository extends JpaRepository<ClientAccount, UUID>, JpaSpecificationExecutor<ClientAccount> {
    @EntityGraph(attributePaths = {ClientAccountFields.BANK_ACCOUNTS})
    Optional<ClientAccount> findWithBankAccountsByInnClient(String inn);

}
