package ru.astondevs.evergreen.scoring_server.controller.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ru.astondevs.evergreen.scoring_server.config.FeignConfig;
import ru.astondevs.evergreen.scoring_server.dto.response.AccountOperationsResponseDTO;
import ru.astondevs.evergreen.scoring_server.dto.response.CurrentAccountCashFlowRatioResponseDto;
import java.util.UUID;

@FeignClient(
        name = "currentaccount-service",
        url = "${feign.client.config.gateway-service.url}",
        configuration = FeignConfig.class
)
public interface GatewayCurrentAccountClient {

    @GetMapping("api/v1.0/currentaccount-service/cashFlowRatio/{clientId}")
    ResponseEntity<CurrentAccountCashFlowRatioResponseDto> getDataForCashFlowRatio(@PathVariable UUID clientId);

    @GetMapping("/api/v1.0/currentaccount-service/avgDailyTurnover/{clientId}")
    ResponseEntity<AccountOperationsResponseDTO> getAccountOperations(@PathVariable UUID clientId);

}
