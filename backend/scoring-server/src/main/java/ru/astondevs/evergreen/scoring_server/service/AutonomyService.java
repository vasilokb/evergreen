package ru.astondevs.evergreen.scoring_server.service;

import ru.astondevs.evergreen.scoring_server.dto.request.AutonomyRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.AutonomyResponseDto;

public interface AutonomyService {

    AutonomyResponseDto calculateAutonomyService(AutonomyRequestDto autonomyRequestDto);

}
