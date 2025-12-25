package aston.lab.currentaccount.integration.kafka.producer.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Data
public class DeleteAcceptDto {

    private String recipient;
    private String phoneNumber;
    private String channel;
    private Body body;

    @Getter
    @Setter
    @Data
    public static class Body {
        private String accountNumber;
        private UUID deleteManagerId;
    }
}