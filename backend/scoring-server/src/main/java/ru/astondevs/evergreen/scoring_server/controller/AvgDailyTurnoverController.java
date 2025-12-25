package ru.astondevs.evergreen.scoring_server.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ru.astondevs.evergreen.scoring_server.dto.response.AvgDailyTurnoverResponseDto;
import ru.astondevs.evergreen.scoring_server.dto.response.ErrorResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import java.time.LocalDateTime;
import java.util.UUID;

@Tag(name = "EP 13.9 Cредний дневной оборот по счёту")
public interface AvgDailyTurnoverController {

    @Operation(summary = "Расcчитать средний дневной оборот по клиенту")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Успешный расчет",
                    content = @Content(schema = @Schema(implementation = AvgDailyTurnoverResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Клиент не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))

    })
    @GetMapping("/api/scoring/v1.0/avgDailyTurnover/{clientId}")
    ResponseEntity<AvgDailyTurnoverResponseDto> getAverageDailyTurnover(@PathVariable UUID clientId);

    @ExceptionHandler(ResourceNotFoundException.class)
    default ResponseEntity<ErrorResponseDto> handleClientNotFoundException(ResourceNotFoundException ex) {
        ErrorResponseDto error = new ErrorResponseDto(
                "Данные не найдены",
                "NOT_FOUND",
                ex.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(404).body(error);
    }

    @ExceptionHandler(Exception.class)
    default ResponseEntity<ErrorResponseDto> handleGenericException(Exception ex) {
        ErrorResponseDto error = new ErrorResponseDto(
                "Ошибка сервера. Повторите попытку позже",
                "INTERNAL_SERVER_ERROR",
                "Unexpected error occurred",
                LocalDateTime.now()
        );
        return ResponseEntity.status(500).body(error);
    }

}