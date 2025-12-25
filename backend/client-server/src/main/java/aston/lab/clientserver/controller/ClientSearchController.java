package aston.lab.clientserver.controller;

import aston.lab.clientserver.dto.response.ClientSearchResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;

public interface ClientSearchController {

    @Operation(
            summary = "EP 3.4 Поиск клиентов по названию, ИНН или ОГРН",
            description = "Проводит поиск клиентов по юридическому названию, ИНН или ОГРН. Возвращает список клиентов."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Клиенты найдены",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "400", description = "Неверные параметры запроса",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "404", description = "Клиенты не найдены",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера",
                    content = @Content(mediaType = "application/json"))
    })
    ResponseEntity<ClientSearchResponseDto> searchClients(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "inn", required = false) String inn,
            @RequestParam(name = "ogrn", required = false) String ogrn
    );

}
