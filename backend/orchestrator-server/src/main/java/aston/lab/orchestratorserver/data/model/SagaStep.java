package aston.lab.orchestratorserver.data.model;

import aston.lab.orchestratorserver.data.constant.ScenarioType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SagaStep {

    @Id
    @UuidGenerator
    private UUID id;

    @Column(nullable = false)
    private String stepName;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ScenarioType scenarioType;

    @Column(nullable = false)
    private int stepOrder;

    @Column(nullable = false)
    private String serviceName;

    @Column(nullable = false)
    private String actionEndpoint;

    private String compensationEndpoint;

    private int expectedStatus;

    private int maxRetries;

    private int retryInterval;
}
