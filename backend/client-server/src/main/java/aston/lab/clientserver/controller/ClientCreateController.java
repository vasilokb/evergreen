package aston.lab.clientserver.controller;

import aston.lab.clientserver.dto.request.ClientRequestDto;
import aston.lab.clientserver.dto.response.ClientResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.hibernate.validator.constraints.UUID;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

public interface ClientCreateController {

    @Operation(
            summary = "EP 3.1 Создание клиента",
            description = "Создает нового клиента и возвращает тело."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Клиент успешно создан",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClientRequestDto.class))),
            @ApiResponse(responseCode = "400", description = "Неверные входные данные",
                    content = @Content(mediaType = "application/json", schema = @Schema(type = "string")))
    })
    ClientResponseDto createClient(@RequestBody @Valid ClientRequestDto clientRequestDto,
                                          @RequestHeader("X-User-Id") @UUID String requestEmployeeId);

}