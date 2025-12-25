package ru.astondevs.evergreen.scoring_server.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.astondevs.evergreen.scoring_server.data.model.AccountHistory;
import ru.astondevs.evergreen.scoring_server.dto.AccountHistoryWithDateDto;
import java.util.Optional;
import java.util.UUID;

public interface AccountHistoryRepository extends JpaRepository<AccountHistory, UUID> {

    Optional<AccountHistory> findByClientId(UUID clientId);

    @Query(value = """
            SELECT new ru.astondevs.evergreen.scoring_server.dto.AccountHistoryWithDateDto(ah, ad)
            FROM AccountHistory ah
            JOIN AccountDate ad ON ad.accountHistory = ah
            WHERE ah.curAccId = :curAccId
            """)
    Optional<AccountHistoryWithDateDto> findAccountHistoryWithDateByCurAccId(String curAccId);

}
