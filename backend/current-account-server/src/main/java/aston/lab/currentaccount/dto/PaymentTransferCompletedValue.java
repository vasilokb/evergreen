package aston.lab.currentaccount.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentTransferCompletedValue {
    private String recipient;
    private String phoneNumber;
    private String channel;
    private TransactionData body;
}
