package ru.astondevs.evergreen.scoring_server.data.repository;

import jakarta.persistence.Tuple;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.astondevs.evergreen.scoring_server.data.model.CreditHistory;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CreditHistoryRepository extends JpaRepository<CreditHistory, UUID> {

    Optional<CreditHistory> findByClientInn(String inn);

    Optional<CreditHistory> findByClientId(UUID clientId);

    @Query(value = """
       SELECT ch AS creditHistory, chd AS creditHistoryDate
       FROM CreditHistory ch
       LEFT JOIN CreditHistoryDate chd ON chd.creditHistory = ch
       WHERE ch.client.id = :clientId
       """)
    List<Tuple> findCreditHistoryWithDates(UUID clientId);

}
