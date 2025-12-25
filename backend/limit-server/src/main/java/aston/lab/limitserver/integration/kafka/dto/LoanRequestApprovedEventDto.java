package aston.lab.limitserver.integration.kafka.dto;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanRequestApprovedEventDto {

    private UUID requestId;
    private String nameClient;
    private UUID clientId;
    private Long mainRequestId;
    private String status;
    private BigDecimal approvedAmount;
    private Integer approvedTermMonths;
    private String email;
}
