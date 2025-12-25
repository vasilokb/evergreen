package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.dto.response.PositionsResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@Tag(name = "PositionController")
public interface PositionController {

    @Operation(
            summary = "EP 2.2.1.2 Получение списка позиций",
            description = "Возвращает список должностей для отображения"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Данные по должностям успешно получены",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = PositionsResponseDto.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Некорректный запрос. Проверьте параметры."),
            @ApiResponse(responseCode = "404", description = "Информация не найдена."),
            @ApiResponse(responseCode = "500", description = "Ошибка сервера.")
    })
    ResponseEntity<PositionsResponseDto> getAllPositions();

}
