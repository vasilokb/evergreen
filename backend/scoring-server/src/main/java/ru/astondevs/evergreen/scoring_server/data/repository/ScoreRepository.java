package ru.astondevs.evergreen.scoring_server.data.repository;

import jakarta.persistence.Tuple;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.astondevs.evergreen.scoring_server.data.model.Score;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScoreRepository extends JpaRepository<Score, UUID> {

    Optional<Score> findByClientId(UUID clientId);

    @Query(value = """
       SELECT s AS Score, ah AS AccountHistory
       FROM Score s
       JOIN s.client c
       LEFT JOIN AccountHistory ah ON ah.client = c
       WHERE c.id = :clientId
       """)
    List<Tuple> findScoreWithAccountHistories(UUID clientId);

}
