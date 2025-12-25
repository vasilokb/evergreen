package ru.astondevs.evergreen.scoring_server.service;

import ru.astondevs.evergreen.scoring_server.dto.response.PreliminaryDecisionNotificationResponseDto;
import java.util.UUID;

public interface PreliminaryDecisionNotificationService {

    PreliminaryDecisionNotificationResponseDto getPreliminaryDecisionNotification(UUID clientId);

}
