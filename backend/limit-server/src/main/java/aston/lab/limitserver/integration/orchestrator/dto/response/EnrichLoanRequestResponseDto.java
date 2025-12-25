package aston.lab.limitserver.integration.orchestrator.dto.response;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrichLoanRequestResponseDto {

    private UUID requestId;
    private String nameClient;
    private UUID clientId;
    private Long mainRequestId;
    private String status;
    private String recipient;
}
