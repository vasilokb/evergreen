package aston.lab.clientserver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestHeader;

public interface FormOwnershipController {

    @Operation(
            summary = "EP 3.1.2 Получение всех записей из таблицы form_ownership",
            description = "Ресурс позволяет получить все записи из БД MS Client таблицы form_ownership"
    )
    @ApiResponses(value = {
                     @ApiResponse(responseCode = "404", description = "Информация не найдена",
                    content = @Content(mediaType = "application/json", schema = @Schema(type = "string")))
    })
    ResponseEntity<?> findAllFormOwnerships(@RequestHeader("X-User-Id") String userId,
    @RequestHeader("X-User-Role") String userRole);

}
