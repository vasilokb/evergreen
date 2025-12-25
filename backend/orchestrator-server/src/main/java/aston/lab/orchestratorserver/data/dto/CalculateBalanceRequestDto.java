package aston.lab.orchestratorserver.data.dto;

import java.util.UUID;

public record CalculateBalanceRequestDto(UUID loanRequestId, int subRequestAmount) {}
