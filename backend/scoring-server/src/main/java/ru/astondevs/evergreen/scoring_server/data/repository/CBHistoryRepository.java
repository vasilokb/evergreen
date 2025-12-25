package ru.astondevs.evergreen.scoring_server.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.astondevs.evergreen.scoring_server.data.model.CBHistory;
import java.util.UUID;

public interface CBHistoryRepository extends JpaRepository<CBHistory, UUID> {

}
