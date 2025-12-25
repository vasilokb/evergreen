package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.dto.response.rates.widget.ExchangeRatesWidgetResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDate;

@Tag(name = "EmployeeCurrencyController", description = "API для получения информации о курсах валют")
public interface EmployeeCurrencyController {

    @Operation(summary = "EP 8.3 Получение актуальной информации о курсах валют",
            description = "Возвращает курсы валют (USD, EUR, GBP, CNY, KZT, BYN) относительно RUB на указанную дату")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Курсы валют успешно получены"),
            @ApiResponse(responseCode = "400", description = "Неверный формат даты. Ожидается YYYY-MM-DD"),
            @ApiResponse(responseCode = "404", description = "Курсы на указанную дату не найдены"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервиса")
    })
    ResponseEntity<ExchangeRatesWidgetResponseDto> getExchangeRates(
            @Parameter(description = "Дата для получения курсов в формате YYYY-MM-DD. Если не указана — берётся текущая дата")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    );

}
