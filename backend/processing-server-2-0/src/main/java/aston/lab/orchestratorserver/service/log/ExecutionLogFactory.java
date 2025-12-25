package aston.lab.orchestratorserver.service.log;

import aston.lab.orchestratorserver.data.constant.ExecutionStatus;
import aston.lab.orchestratorserver.data.model.ExecutionLog;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import io.r2dbc.postgresql.codec.Json;
import lombok.RequiredArgsConstructor;
import java.time.OffsetDateTime;

@RequiredArgsConstructor
public class ExecutionLogFactory {

    public static ExecutionLog of(
            Saga saga,
            SagaStep step,
            ExecutionStatus status,
            String requestBody,
            String responseBody,
            String errorMessage
    ) {
        Json jsonRequestBody = requestBody != null ? Json.of(requestBody) : null;
        Json jsonResponseBody = responseBody != null ? Json.of(responseBody) : null;

        return new ExecutionLog(
                null,
                saga.id(),
                step.id(),
                status,
                jsonRequestBody,
                jsonResponseBody,
                errorMessage,
                OffsetDateTime.now()
        );
    }

}
