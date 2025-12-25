package ru.astondevs.evergreen.scoring_server.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import ru.astondevs.evergreen.scoring_server.dto.request.AutonomyRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.AutonomyResponseDto;

public interface AutonomyController {

    @Operation(
            summary = "EP 13.12 Коэффициент автономии",
            description = "Получения данных от пользователя с последующим расчетом коэффициента автономии с " +
                    "последующим сохранением в базу данных"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешный расчет коэффициент автономии"),
            @ApiResponse(responseCode = "400", description = "Данные введены некорректно, повторите ввод"),
            @ApiResponse(responseCode = "404", description = "Данные не найдены"),
            @ApiResponse(responseCode = "500", description = "Ошибка сохранения показателя")
    })
    ResponseEntity<AutonomyResponseDto> calculateAutonomy(@RequestBody @Valid AutonomyRequestDto autonomyRequestDto);

}
