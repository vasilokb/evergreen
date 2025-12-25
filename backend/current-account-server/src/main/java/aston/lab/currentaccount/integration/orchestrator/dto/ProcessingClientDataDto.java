package aston.lab.currentaccount.integration.orchestrator.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ProcessingClientDataDto {

    private UUID clientId;
    private String recipientEmail;
    private String phoneNumber;

}
