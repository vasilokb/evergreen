package aston.lab.loanrequest.integration.limit.dto.response;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class LimitAutofillResponseDto {

    private BigDecimal approvedAmount;

    private BigDecimal remainingAmount;

    private BigDecimal approvedRate;
}
