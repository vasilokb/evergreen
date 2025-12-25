package aston.lab.orchestratorserver.integration.client.dto.response;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientContactDataDto {

    private UUID clientId;
    private String recipient;
    private String number;
}
