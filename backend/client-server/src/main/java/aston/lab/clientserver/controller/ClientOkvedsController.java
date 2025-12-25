package aston.lab.clientserver.controller;

import aston.lab.clientserver.dto.response.ClientOkvedDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import java.util.List;

public interface ClientOkvedsController {

    @Operation(
            summary = "EP 3.1.3 Получение всех записей из таблицы okved",
            description = "Ресурс позволяет получить все записи из БД MS Client таблицы okved"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Получены все записи ОКВЕД",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = ClientOkvedDTO.class))
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Записи ОКВЕД не найдены")
    })
    ResponseEntity<List<ClientOkvedDTO>> findAll();

}