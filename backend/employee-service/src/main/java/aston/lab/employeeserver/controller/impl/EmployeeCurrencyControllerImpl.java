package aston.lab.employeeserver.controller.impl;

import aston.lab.employeeserver.controller.EmployeeCurrencyController;
import aston.lab.employeeserver.controller.feign.CurrencyGatewayClient;
import aston.lab.employeeserver.dto.response.rates.widget.ExchangeRatesWidgetResponseDto;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/employee")
@RequiredArgsConstructor
public class EmployeeCurrencyControllerImpl implements EmployeeCurrencyController {

    private final CurrencyGatewayClient currencyGatewayClient;

    @Override
    @GetMapping(value = "/exchange-rates", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ExchangeRatesWidgetResponseDto> getExchangeRates(
            @Parameter(description = "Дата для получения курсов в формате YYYY-MM-DD. Если не указана — берётся текущая дата")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        if (date == null) {
            date = LocalDate.now();
        }
        ExchangeRatesWidgetResponseDto response = currencyGatewayClient.getCurrencyRates(date);
        return ResponseEntity.ok(response);
    }

}
