package aston.lab.limitserver.integration.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpirationMessageDto {

    private String requestId;
    private String mainRequestId;
    private String nameClient;
    private String status;
    private String decisionValidUntil;
}
