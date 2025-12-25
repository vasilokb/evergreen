package aston.lab.gatewayserver.dto.response;

import lombok.Builder;
import java.util.List;

@Builder
public record TokenValidationResponseDto(String accountId, List<String> roles) {

}
