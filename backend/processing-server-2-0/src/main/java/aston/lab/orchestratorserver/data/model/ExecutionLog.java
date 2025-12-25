package aston.lab.orchestratorserver.data.model;

import aston.lab.orchestratorserver.data.constant.ExecutionStatus;
import io.r2dbc.postgresql.codec.Json;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

@Table("execution_log")
public record ExecutionLog(
        @Id UUID id,

        @Column("saga_id")
        UUID sagaId,

        @Column("saga_step_id")
        UUID sagaStepId,

        @Column("status")
        ExecutionStatus status,

        @Column("request_body")
        Json requestBody,

        @Column("response_body")
        Json responseBody,

        @Column("error_message")
        String errorMessage,

        @Column("executed_at")
        OffsetDateTime executedAt
) {

}
