package aston.lab.employeeserver.controller.feign;

import aston.lab.employeeserver.dto.response.rates.widget.ExchangeRatesWidgetResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDate;

@FeignClient(name = "gateway-service", url = "${services.gateway.url}")
public interface CurrencyGatewayClient {

    @GetMapping("/api/gateway/currency-rates")
     ExchangeRatesWidgetResponseDto getCurrencyRates(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);

}
