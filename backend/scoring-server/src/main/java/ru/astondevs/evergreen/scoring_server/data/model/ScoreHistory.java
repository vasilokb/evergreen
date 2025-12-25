package ru.astondevs.evergreen.scoring_server.data.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "score_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScoreHistory {

    @EmbeddedId
    private ScoreHistoryId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", insertable = false, updatable = false)
    private Client client;

    @Column(name = "score_point", nullable = false)
    private Integer scorePoint;

}
