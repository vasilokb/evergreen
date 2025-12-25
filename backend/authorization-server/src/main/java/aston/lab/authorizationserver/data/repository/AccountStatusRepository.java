package aston.lab.authorizationserver.data.repository;

import aston.lab.authorizationserver.data.model.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AccountStatusRepository extends JpaRepository<AccountStatus, UUID> {

    List<AccountStatus> findAllByIsDeletedFalse();

}