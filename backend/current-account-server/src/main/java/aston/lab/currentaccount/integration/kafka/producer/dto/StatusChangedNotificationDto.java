package aston.lab.currentaccount.integration.kafka.producer.dto;

import lombok.*;

import java.util.Map;


@Getter
@Setter
@Data
@RequiredArgsConstructor
public class StatusChangedNotificationDto {

    private String recipient;
    private String phoneNumber;
    private String channel;
    private Map<String, String> body;
    
}
