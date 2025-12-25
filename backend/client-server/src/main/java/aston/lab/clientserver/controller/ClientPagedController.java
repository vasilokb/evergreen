package aston.lab.clientserver.controller;

import aston.lab.clientserver.api.RateLimitApiResponses;
import aston.lab.clientserver.api.StandardApiResponses;
import aston.lab.clientserver.dto.request.ClientPageRequestDto;
import aston.lab.clientserver.dto.response.ClientPagedResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;

public interface ClientPagedController {

    @Operation(
            summary = "EP 3.5 Получение данных о клиентах",
            description = "Получение списка клиентов с пагинацией, сортировкой и фильтрацией"
    )
    @StandardApiResponses
    @RateLimitApiResponses
    ResponseEntity<ClientPagedResponseDto> getClientsData(@Valid ClientPageRequestDto requestDto);

}
