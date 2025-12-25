package aston.lab.gatewayserver.controller.employee;

import aston.lab.gatewayserver.dto.response.widget.rates.ExchangeRatesResponseDto;
import aston.lab.gatewayserver.service.widget.CurrencySoapService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/gateway")
@RequiredArgsConstructor
public class CurrencyGatewayController {

    private final CurrencySoapService soapService;

    @Operation(summary = "Получение курсов валют от ЦБ РФ по дате",
            description = "Возвращает курсы валют (USD, EUR, GBP, CNY, KZT, BYN) относительно RUB")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Курсы валют успешно получены"),
            @ApiResponse(responseCode = "400", description = "Неверный формат даты. Ожидается YYYY-MM-DD"),
            @ApiResponse(responseCode = "500", description = "Ошибка при вызове SOAP сервиса")
    })
    @GetMapping("/currency-rates")
    public ExchangeRatesResponseDto getCurrencyRates(
            @Parameter(description = "Дата для получения курсов в формате YYYY-MM-DD. Если не указана — берётся текущая дата")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) throws Exception {

        if (date == null) {
            date = LocalDate.now();
        }

        return soapService.getRatesByDate(date);
    }

}
