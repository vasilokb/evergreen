package aston.lab.gatewayserver.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;


@Builder
public record ValidateTokenRequestDto (String accessToken) {

}
