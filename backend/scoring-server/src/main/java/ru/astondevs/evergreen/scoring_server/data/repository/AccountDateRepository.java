package ru.astondevs.evergreen.scoring_server.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.astondevs.evergreen.scoring_server.data.model.AccountDate;

import java.util.Optional;
import java.util.UUID;

public interface AccountDateRepository extends JpaRepository<AccountDate, UUID> {

    Optional<AccountDate> findByAccountHistoryClientId(UUID clientId);

}



