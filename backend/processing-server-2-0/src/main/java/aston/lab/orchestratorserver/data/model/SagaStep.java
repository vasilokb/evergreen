package aston.lab.orchestratorserver.data.model;

import aston.lab.orchestratorserver.data.constant.ScenarioType;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import java.util.UUID;

@Table("saga_step")
public record SagaStep(
        @Id UUID id,

        @Column("step_name")
        String stepName,

        @Column("scenario_type")
        ScenarioType scenarioType,

        @Column("step_order")
        int stepOrder,

        @Column("service_name")
        String serviceName,

        @Column("action_endpoint")
        String actionEndpoint,

        @Column("compensation_endpoint")
        String compensationEndpoint,

        @Column("expected_status")
        int expectedStatus,

        @Column("max_retries")
        int maxRetries,

        @Column("retry_interval")
        int retryInterval
) {

}
