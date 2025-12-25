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
import ru.astondevs.evergreen.scoring_server.dto.request.LiquidityRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.LiquidityResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.response.ErrorResponse;

public interface LiquidityController {

    @Operation(
            summary = "EP 13.11 Коэффициент текущей ликвидности",
            description = """
                    Данный метод позволяет рассчитать коэффициент текущей ликвидности для клиента
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.BAD_REQUEST,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "status": 400,
                                                "message": "Данные введены некорректно, повторите ввод"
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
                                                "message": "Ошибка сохранения показателя"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<LiquidityResponseDto> getLiquidity(@RequestBody @Valid LiquidityRequestDto liquidityRequestDto);

}
