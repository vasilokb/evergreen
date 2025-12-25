package ru.astondevs.evergreen.scoring_server.dto.response;

import lombok.Builder;
import java.util.UUID;

@Builder
public record PreliminaryDecisionNotificationResponseDto(

        UUID scoreId,

        Integer scorePoint
) {

}
