package aston.lab.orchestratorserver.data.dto;

import java.util.UUID;

public record LimitInfoResponseDto(
        UUID limitId,
        UUID loanRequestId,
        Integer approvedAmount,
        Integer approvedTermMonths,
        Integer remainingAmount,
        Double approvedRate) {}
