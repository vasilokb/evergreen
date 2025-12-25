package aston.lab.orchestratorserver.data.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LoanRequestDataDto {

    String nameClient;
    String innClient;
    String ogrnClient;
    String formOwnership;
    String okvedClient;
}
