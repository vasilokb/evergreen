package ru.astondevs.evergreen.scoring_server.data.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedDate;
import ru.astondevs.evergreen.scoring_server.annotation.ValidInn;
import ru.astondevs.evergreen.scoring_server.annotation.ValidOgrn;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "client")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    private UUID id;

    @Column(name = "inn", length = 12, nullable = false, unique = true)
    @ValidInn
    private String inn;

    @Column(name = "ogrn", length = 15, nullable = false, unique = true)
    @ValidOgrn
    private String ogrn;

    @Column(name = "address_legal", length = 255, nullable = false)
    private String addressLegal;

    @CreatedBy
    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @Column(name = "is_active", nullable = false)
    private boolean isActive;

}
