package ru.astondevs.evergreen.scoring_server.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.astondevs.evergreen.scoring_server.data.model.ScoreHistory;
import ru.astondevs.evergreen.scoring_server.data.model.ScoreHistoryId;
import java.util.List;
import java.util.UUID;

@Repository
public interface ScoreHistoryRepository extends JpaRepository<ScoreHistory, ScoreHistoryId> {

    @Query("SELECT s FROM ScoreHistory s WHERE s.id.clientId = :clientId ORDER BY s.id.scoreDate ASC")
    List<ScoreHistory> findByClientId(UUID clientId);

}
