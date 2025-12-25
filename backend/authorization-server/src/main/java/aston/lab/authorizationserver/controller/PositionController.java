package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.dto.response.PositionsResponseDto;
import aston.lab.authorizationserver.exception.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@Tag(name = "PositionController")
public interface PositionController {

    @Operation(
            summary = "EP 2.2.1.2 Получение списка должностей",
            description = "Получение списка должностей для отображения в выпадающем списке"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Должности успешно получены"
            ),
            @ApiResponse(responseCode = "401",
                    description = "Срок действия токена истек",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject("{ \"status\": 401, \"message\": \"Срок действия токена истек\" }")
                    )
            ),
            @ApiResponse(
                    responseCode = "403", description = "Доступ запрещен",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject("{ \"status\": 403, \"message\": \"Доступ запрещен\" }")
                    )
            ),
    })
    ResponseEntity<PositionsResponseDto> getAllPositions();

}
