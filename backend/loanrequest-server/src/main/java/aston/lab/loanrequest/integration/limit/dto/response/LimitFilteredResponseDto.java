package aston.lab.loanrequest.integration.limit.dto.response;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LimitFilteredResponseDto {

    private UUID limitId;

    private UUID loanRequestId;

    private BigDecimal approvedAmount;

    private Integer approvedTermMonths;

    private Long remainingAmount;
}
