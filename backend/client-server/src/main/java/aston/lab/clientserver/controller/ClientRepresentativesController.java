package aston.lab.clientserver.controller;

import aston.lab.clientserver.dto.response.ClientRepresentativeDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import java.util.List;

public interface ClientRepresentativesController {

    @Operation(
            summary = "EP 3.1.1 Получение всех записей из таблицы client_representative",
            description = "Данный метод позволяет получать все записи из таблицы client_representative MS Client"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешно получены все представители клиента"),
            @ApiResponse(responseCode = "404", description = "Представители клиента не найдены"),
    })
    ResponseEntity<List<ClientRepresentativeDto>> getAllClientRepresentatives();

}
