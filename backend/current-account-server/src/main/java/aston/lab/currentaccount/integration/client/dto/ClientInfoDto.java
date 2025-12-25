package aston.lab.currentaccount.integration.client.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ClientInfoDto {
    private String nameClient;
    private String innClient;
    private String ogrnClient;
}
