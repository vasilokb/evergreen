package aston.lab.currentaccount.dto;

import aston.lab.currentaccount.data.constant.TypeTransaction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionData {
    private UUID transactionId;
    private BigDecimal amount;
    private String currency;
    private OffsetDateTime transactionTimestamp;
    private TypeTransaction typeTransaction;
}
