package ru.astondevs.evergreen.scoring_server.controller.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ru.astondevs.evergreen.scoring_server.config.FeignConfig;
import ru.astondevs.evergreen.scoring_server.dto.response.LoanDealEarlyRepaymentResponseDto;
import java.util.UUID;

@FeignClient(
        name = "loandeal-service",
        url = "${feign.client.config.gateway-service.url}",
        configuration = FeignConfig.class
)
public interface GatewayLoanDealClient {

    @GetMapping("api/v1.0/loandeal-service/credit-history/earlyRepayment/{clientId}")
    ResponseEntity<LoanDealEarlyRepaymentResponseDto> getDataForEarlyRepayment(@PathVariable UUID clientId);

}
