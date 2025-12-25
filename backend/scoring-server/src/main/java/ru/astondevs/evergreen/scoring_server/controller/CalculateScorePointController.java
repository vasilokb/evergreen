package ru.astondevs.evergreen.scoring_server.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import ru.astondevs.evergreen.scoring_server.dto.response.CalculateScorePointResponseDto;

import java.util.UUID;

@Tag(name = "CalculateScorePointController")
public interface CalculateScorePointController {

    @Operation(
            summary = "EP 13.17 Получение балла скоринга",
            description = """
                    Данный метод позволяет рассчитать балл скоринга, сохранить в базу данных
                    и отправить его клиенту
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешный расчет скоринга"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации параметров"),
            @ApiResponse(responseCode = "404", description = "Данные не найдены"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    ResponseEntity<CalculateScorePointResponseDto> calculateScorePoint(@PathVariable UUID clientId);

}
