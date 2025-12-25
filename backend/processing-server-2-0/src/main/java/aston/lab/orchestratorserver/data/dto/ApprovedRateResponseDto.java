package aston.lab.orchestratorserver.data.dto;

import java.util.UUID;

public record ApprovedRateResponseDto(UUID loanRequestId, Integer approvedRate) {

}
