package aston.lab.gatewayserver.dto.response.widget.rates;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CurrencyRateDto {
    private String vcode;
    private String vname;
    private int vnom;
    private BigDecimal vcurs;

}