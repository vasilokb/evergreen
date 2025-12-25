package ru.astondevs.evergreen.scoring_server.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryScoreResponseDto;

import java.util.UUID;

@Tag(name = "CreditHistoryScoreController")
public interface CreditHistoryScoreController {

    @Operation(
            summary = "EP 13.6 Кредитная история в банке",
            description = """
                    Данный метод позволяет рассчитать показатель кредитной истории,
                    сохранить в базу данных и отправить его клиенту
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешный расчет показателя кредитной истории"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации параметров"),
            @ApiResponse(responseCode = "404", description = "Данные не найдены"),
            @ApiResponse(responseCode = "500", description = "Ошибка сервера. Повторите попытку позже")
    })
    ResponseEntity<CreditHistoryScoreResponseDto> calculateCreditHistoryScore(@PathVariable UUID clientId);

}
