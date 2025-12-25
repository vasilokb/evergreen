package ru.astondevs.evergreen.scoring_server.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import ru.astondevs.evergreen.scoring_server.dto.response.ScorePointResponseDto;

import java.util.UUID;

@Tag(name = "ScorePointController")
public interface ScorePointController {

    @Operation(
            summary = "EP 13.1.2 Оценка и присвоение категории клиенту",
            description = """
                    Данный метод позволяет получить скор балл для отправки его в
                    MS Client и последующего присвоения категории клиенту
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешное получение балла скоринга"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации параметров"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    ResponseEntity<ScorePointResponseDto> getScorePoint(@PathVariable UUID id);

}
