package ru.astondevs.evergreen.scoring_server.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountOperationsResponseDTO(
        UUID clientId,
        BigDecimal incomingAmount,
        BigDecimal expenseAmount,
        Long totalDays,
        String status
){}
