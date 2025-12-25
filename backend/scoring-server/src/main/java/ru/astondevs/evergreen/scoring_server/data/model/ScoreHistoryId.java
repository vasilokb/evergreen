package ru.astondevs.evergreen.scoring_server.data.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScoreHistoryId implements Serializable {

    @Column(name = "score_date", nullable = false)
    private LocalDate scoreDate;

    @Column(name = "client_id", nullable = false)
    private UUID clientId;

}
