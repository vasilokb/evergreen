package aston.lab.clientserver.controller;

import aston.lab.clientserver.dto.request.ClientRequestDto;
import aston.lab.clientserver.dto.response.ClientUpdateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.UUID;

public interface ClientUpdateController {

    @Operation(
            summary = "EP 3.2 Обновление данных о клиенте",
            description = "Данный метод позволяет обновлять данные о клиенте и сохранять их в БД "
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Клиент успешно изменен"),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    ResponseEntity<ClientUpdateResponse> updateClient(@PathVariable UUID clientId,
                                                          @Valid @RequestBody ClientRequestDto clientRequestDto);

}

