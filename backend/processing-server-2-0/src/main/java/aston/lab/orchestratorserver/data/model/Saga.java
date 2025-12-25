package aston.lab.orchestratorserver.data.model;

import aston.lab.orchestratorserver.data.constant.Initiator;
import aston.lab.orchestratorserver.data.constant.SagaStatus;
import aston.lab.orchestratorserver.data.constant.ScenarioType;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

@Table("saga")
public record Saga(
        @Id UUID id,

        @Column("loan_request_id")
        String loanRequestId,

        @Column("scenario_type")
        ScenarioType scenarioType,

        @Column("current_step")
        int currentStep,

        @Column("status")
        SagaStatus status,

        @Column("initiator")
        Initiator initiator,

        @Column("created_at")
        OffsetDateTime createdAt,

        @Column("last_modified_at")
        OffsetDateTime lastModifiedAt
) {

}
