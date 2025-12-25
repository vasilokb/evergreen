package ru.astondevs.evergreen.scoring_server.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import ru.astondevs.evergreen.scoring_server.dto.response.ScoreHistoryResponseDto;
import java.util.List;
import java.util.UUID;

@Tag(name = "История рейтинга")
public interface ScoreHistoryController {

    @Operation(summary = "Получение истории изменения скор-рейтинга клиента")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "История успешно получена"),
            @ApiResponse(responseCode = "204", description = "История отсутствует"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    ResponseEntity<List<ScoreHistoryResponseDto>> getScoreHistory(@PathVariable UUID clientId);

}
