package ru.astondevs.evergreen.scoring_server.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import ru.astondevs.evergreen.scoring_server.constant.ResponseCode;
import ru.astondevs.evergreen.scoring_server.dto.response.AccountHistoryResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.response.ErrorResponse;
import java.util.UUID;

public interface AccountHistoryController {

    @Operation(
            summary = "EP 13.10 История операций по счетам",
            description = """
                    Данный метод позволяет рассчитать и сохранить в базе данных историю операций по счетам
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.NOT_FOUND,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                        {
                                            "status": 404,
                                            "message": "Данные не найдены"
                                        }
                                        """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.SERVER_ERROR,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "status": 500,
                                                "message": "Ошибка сервера. Повторите попытку позже"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<AccountHistoryResponseDto> getAccountHistory(@PathVariable UUID accountId);

}
