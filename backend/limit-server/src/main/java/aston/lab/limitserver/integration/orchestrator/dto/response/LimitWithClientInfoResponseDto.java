package aston.lab.limitserver.integration.orchestrator.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LimitWithClientInfoResponseDto {

    private String recipient;
    private UUID requestId;
    private Long mainRequestId;
    private String nameClient;
    private String status;
    private OffsetDateTime decisionValidUntil;
}
