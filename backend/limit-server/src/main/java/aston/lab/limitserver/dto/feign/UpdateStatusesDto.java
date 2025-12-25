package aston.lab.limitserver.dto.feign;

import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateStatusesDto {

    private List<UUID> loanRequestId;
    private String status;
}
