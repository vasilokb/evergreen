package ru.astondevs.evergreen.scoring_server.dto.response;

import lombok.Builder;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record CreditHistoryBKIResponseDto(
        UUID client_id,
        Integer amount,
        Integer balance_amount,
        Integer overdue,
        String status,
        LocalDateTime issue_date
) {}
