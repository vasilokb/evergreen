package aston.lab.limitserver.integration.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanRequestApprovedNotificationDto {

    private String key;
    private String recipient;
    private String channel;
    private LoanRequestApprovedEventDto body;
}
