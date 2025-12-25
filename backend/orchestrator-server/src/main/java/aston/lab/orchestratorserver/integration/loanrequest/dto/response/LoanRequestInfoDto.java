package aston.lab.orchestratorserver.integration.loanrequest.dto.response;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoanRequestInfoDto {

    private UUID requestId;
    private Long mainRequestId;
    private UUID clientId;
    private String nameClient;
    private String status;
}
