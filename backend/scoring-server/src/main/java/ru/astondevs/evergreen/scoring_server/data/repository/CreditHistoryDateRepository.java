package ru.astondevs.evergreen.scoring_server.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.astondevs.evergreen.scoring_server.data.model.Client;
import ru.astondevs.evergreen.scoring_server.data.model.CreditHistory;
import ru.astondevs.evergreen.scoring_server.data.model.CreditHistoryDate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CreditHistoryDateRepository extends JpaRepository<CreditHistoryDate, UUID> {

    @Query("""
            SELECT ch
            FROM CreditHistory ch
            LEFT JOIN FETCH ch.creditHistoryDates
            WHERE ch.client.id = :clientId
            """)
    Optional<CreditHistory> findByClientIdWithDates(@Param("clientId") UUID clientId);

    @Query("""
           SELECT chd
           FROM CreditHistoryDate chd
           WHERE chd.creditHistory.client.id = :clientId
           """)
    List<CreditHistoryDate> findByCreditHistoryClientId(@Param("clientId") UUID clientId);

}



