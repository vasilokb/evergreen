package aston.lab.loanrequest.integration.limit.dto.request;

import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class LimitIdRequestDto {

    private final List<UUID> loanRequestId;
}
