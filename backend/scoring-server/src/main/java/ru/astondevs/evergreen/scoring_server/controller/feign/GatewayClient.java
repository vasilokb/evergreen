package ru.astondevs.evergreen.scoring_server.controller.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.astondevs.evergreen.scoring_server.controller.feign.fallback.GatewayClientFallback;

@FeignClient(name = "gateway-server", fallback = GatewayClientFallback.class)
public interface GatewayClient {

    @GetMapping("/api/v1/gateway")
    boolean getHealthCheck(@RequestParam(name = "check", defaultValue = "false") Boolean check);

}
