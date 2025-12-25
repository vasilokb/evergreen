package aston.lab.orchestratorserver.data.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LimitDataDto {

    private BigDecimal approvedAmount;
    private BigDecimal remainingAmount;
    private BigDecimal approvedRate;
}
