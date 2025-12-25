package aston.lab.orchestratorserver.data.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanRequestIdsDto {

    @JsonProperty("loanRequestId")
    private List<UUID> loanRequestId;
}
