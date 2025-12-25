package aston.lab.loanrequest.integration.orchestrator.dto;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ClientIdentityInfoDto {

    private UUID clientId;
    private String clientEmail;
    private String clientPhoneNumber;
}
