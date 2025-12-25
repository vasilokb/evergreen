package aston.lab.limitserver.integration.orchestrator.dto.request;

import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LimitExpirationNotificationDto {

    private UUID loanRequestId;
    private OffsetDateTime decisionValidUntil;
}
