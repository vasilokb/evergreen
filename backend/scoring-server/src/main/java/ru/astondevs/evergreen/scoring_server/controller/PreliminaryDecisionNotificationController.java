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
import ru.astondevs.evergreen.scoring_server.dto.response.PreliminaryDecisionNotificationResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.response.ErrorResponse;
import java.util.UUID;

public interface PreliminaryDecisionNotificationController {

    @Operation(
            summary = "ЕР 13.20 Уведомление о предварительном решении на основании скорбалла",
            description = """
                    Данный метод позволяет получить уведомление о предварительном решении на основании скорбалла
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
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
    ResponseEntity<PreliminaryDecisionNotificationResponseDto> getPreliminaryDecisionNotification(@PathVariable UUID clientId);

}
