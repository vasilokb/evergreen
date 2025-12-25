package ru.astondevs.evergreen.scoring_server.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import ru.astondevs.evergreen.scoring_server.constant.ResponseCode;
import ru.astondevs.evergreen.scoring_server.dto.request.CreditHistoryRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.response.ErrorResponse;

public interface CreditHistoryController {

    @Operation(
            summary = "EP 13.16 Получение кредитной истории из БКИ",
            description = """
                    Данный метод позволяет получить кредитную историю клиента в MS BKI
                    и последующего расчета баллов, необходимых для общего скоринг рейтинга клиента
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.BAD_REQUEST,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject("""
                                    {
                                      "status": 400,
                                      "message": "Данные введены некорректно"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.FORBIDDEN,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "status": 403,
                                                "message": "Доступ запрещен"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.NOT_FOUND,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "status": 404,
                                                "message": "Клиент не найден"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<CreditHistoryResponseDto> getCreditHistory(@RequestBody @Valid CreditHistoryRequestDto creditHistoryRequestDto);

}
