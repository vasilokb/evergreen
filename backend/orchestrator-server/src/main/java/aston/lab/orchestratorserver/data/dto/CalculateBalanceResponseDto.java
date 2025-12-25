package aston.lab.orchestratorserver.data.dto;

import java.util.UUID;

public record CalculateBalanceResponseDto(UUID loanRequestId, int remainingAmount) {}
