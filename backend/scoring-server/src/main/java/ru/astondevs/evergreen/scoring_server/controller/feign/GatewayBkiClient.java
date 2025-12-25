package ru.astondevs.evergreen.scoring_server.controller.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.astondevs.evergreen.scoring_server.config.FeignConfig;
import ru.astondevs.evergreen.scoring_server.dto.request.CreditHistoryRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.BkiResponseDto;
import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryBKIResponseDto;

@FeignClient(
        name = "bki-service",
        url = "${feign.client.config.gateway-service.url}",
        configuration = FeignConfig.class
)
public interface GatewayBkiClient {

    @PostMapping("/api/v1.0/bki/gethistory")
    ResponseEntity<BkiResponseDto> getHistory(@RequestBody CreditHistoryRequestDto creditHistoryRequestDto);

    @GetMapping("/api/v1.0/bki/GetCreditHistory/{inn}")
    ResponseEntity<CreditHistoryBKIResponseDto> getCreditHistoryInn(@PathVariable String inn);

}
