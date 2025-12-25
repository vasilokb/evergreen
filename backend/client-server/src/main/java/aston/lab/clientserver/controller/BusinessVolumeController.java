package aston.lab.clientserver.controller;

import aston.lab.clientserver.dto.response.BusinessVolumeResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import java.util.List;

public interface BusinessVolumeController {

    @Operation(
            summary = "EP 3.1.4 Получение всех записей из таблицы business_volume",
            description = "Ресурс позволяет получить все записи из БД MS Client таблицы business_volume"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Получены все записи размеров бизнеса",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = BusinessVolumeResponseDto.class))
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Записи размеров бизнеса не найдены")
    })
    ResponseEntity<List<BusinessVolumeResponseDto>> getAllBusinessVolumes();

}
